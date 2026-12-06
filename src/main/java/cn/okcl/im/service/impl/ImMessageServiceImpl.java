package cn.okcl.im.service.impl;


import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.exception.BusinessException;
import cn.okcl.im.mapper.*;
import cn.okcl.im.model.dto.MessageQueryDto;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.model.entity.*;
import cn.okcl.im.model.vo.MessageVo;
import cn.okcl.im.service.ImMessageService;
import cn.okcl.im.strategy.message.MessageContentHandler;
import cn.okcl.im.strategy.message.MessageHandlerFactory;
import cn.okcl.im.strategy.push.MessagePushContent;
import cn.okcl.im.strategy.push.MessagePushFactory;
import cn.okcl.im.strategy.push.MessagePushStrategy;
import cn.okcl.im.utils.UserHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 20846
 * @description 针对表【im_message(聊天消息表)】的数据库操作Service实现
 * @createDate 2026-11-09 00:02:09
 */
@Slf4j
@Service
@AllArgsConstructor
public class ImMessageServiceImpl extends ServiceImpl<ImMessageMapper, ImMessage> implements ImMessageService {
    private final ImUserConversationMapper imUserConversationMapper;
    private final ImUserMapper imUserMapper;
    private final ImContactMapper imContactMapper;
    private final MessageHandlerFactory messageHandlerFactory;
    private final MessagePushFactory messagePushFactory;
    private final ImConversationMapper imConversationMapper;
    private final ImGroupMemberMapper imGroupMemberMapper;

    /**
     * 获取用户消息列表
     *
     * @param messageQueryDto 消息查询DTO
     * @return 消息列表
     */
    @Override
    public List<MessageVo> getMessageList(MessageQueryDto messageQueryDto) {
        //获取当前用户ID
        Long userId = UserHolder.getUserId();
        // 1. 权限校验：确认当前用户确实在这个会话里（防止前端改 URL 参数越权偷看别人聊天记录）
        ImUserConversation currentUc = imUserConversationMapper.selectOne(
                new LambdaQueryWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getUserId, userId)
                        .eq(ImUserConversation::getConversationId, messageQueryDto.getConversationId())
        );
        if (currentUc == null) {
            throw new RuntimeException("无权访问该会话"); // 换成你项目的自定义业务异常
        }

        // 限制单次最大拉取条数，防止恶意传大数字拖垮数据库
        int limit = (messageQueryDto.getSize() == null || messageQueryDto.getSize() <= 0) ? 20 : Math.min(messageQueryDto.getSize(), 50);

        // 2. 游标分页查询：按 id 倒序取最新的 limit 条
        List<ImMessage> msgList = this.list(
                new LambdaQueryWrapper<ImMessage>()
                        .eq(ImMessage::getConversationId, messageQueryDto.getConversationId())
                        .lt(messageQueryDto.getLastMessageId() != null, ImMessage::getId, messageQueryDto.getLastMessageId())
                        .orderByDesc(ImMessage::getId)
                        .last("LIMIT " + limit)
        );
        if (CollectionUtils.isEmpty(msgList)) {
            return Collections.emptyList();
        }

        // 3. 批量查询发送者的用户信息
        Set<Long> senderIds = msgList.stream()
                .map(ImMessage::getFromUserId)
                .collect(Collectors.toSet());

        Map<Long, ImUser> userMap = imUserMapper.selectByIds(senderIds).stream()
                .collect(Collectors.toMap(ImUser::getId, Function.identity()));

        // 4. 批量查询好友备注 & 群昵称（用于展示发送者名称：备注 > 群昵称 > 用户昵称）
        Map<Long, String> remarkMap = imContactMapper.selectList(
                        new LambdaQueryWrapper<ImContact>()
                                .eq(ImContact::getUserId, userId)
                                .in(ImContact::getContactUserId, senderIds)
                ).stream()
                .filter(c -> StringUtils.hasText(c.getRemark()))
                .collect(Collectors.toMap(ImContact::getContactUserId, ImContact::getRemark, (a, b) -> a));

        Map<Long, String> groupNickMap = Collections.emptyMap();
        if (currentUc.getConversationType() == ConversationType.GROUP) {
            groupNickMap = imGroupMemberMapper.selectList(
                            new LambdaQueryWrapper<ImGroupMember>()
                                    .eq(ImGroupMember::getGroupId, currentUc.getTargetId())
                                    .in(ImGroupMember::getUserId, senderIds)
                    ).stream()
                    .filter(gm -> StringUtils.hasText(gm.getNickname()))
                    .collect(Collectors.toMap(ImGroupMember::getUserId, ImGroupMember::getNickname, (a, b) -> a));
        }

        // 5. 组装 MessageVo
        Map<Long, String> finalGroupNickMap = groupNickMap;
        List<MessageVo> voList = msgList.stream().map(msg -> {
            MessageVo vo = new MessageVo();
            BeanUtils.copyProperties(msg, vo);
            vo.setSendTime(msg.getCreateTime());

            ImUser sender = userMap.get(msg.getFromUserId());
            // 展示名优先级：好友备注 > 群内昵称 > 用户昵称
            String displayName = remarkMap.getOrDefault(
                    msg.getFromUserId(),
                    finalGroupNickMap.getOrDefault(
                            msg.getFromUserId(),
                            sender != null ? sender.getNickname() : "未知用户"
                    )
            );
            vo.setFromUserName(displayName);
            vo.setFromUserAvatar(sender != null ? sender.getAvatar() : null);
            return vo;
        }).collect(Collectors.toList());

        // 6. 反转列表：数据库是按 id 倒序查出最新的 20 条，前端聊天框是从上到下按时间正序渲染的
        Collections.reverse(voList);
        return voList;
    }

    /**
     * 发送消息
     *
     * @param sendMessageDto 发送消息DTO
     * @return 发送结果结果VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageVo sendMessage(SendMessageDto sendMessageDto) {
        //校验当前消息体中的发送者是否是当前登录用户
        Long loginUserId = UserHolder.getUserId();
        sendMessageDto.setFromUserId(loginUserId);
        //权限校验
        ImUserConversation currentUc = imUserConversationMapper.selectOne(
                new LambdaQueryWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getUserId, loginUserId)
                        .eq(ImUserConversation::getConversationId, sendMessageDto.getConversationId())
        );
        if (currentUc == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "无权在该会话发送消息");
        }
        // 以数据库中的会话类型为准，防止前端篡改
        ConversationType conversationType = currentUc.getConversationType();
        sendMessageDto.setConversationType(conversationType);
        ImGroupMember currentMember = null;
        if (conversationType == ConversationType.GROUP) {
            currentMember = imGroupMemberMapper.selectOne(
                    new LambdaQueryWrapper<ImGroupMember>()
                            .eq(ImGroupMember::getGroupId, currentUc.getTargetId())
                            .eq(ImGroupMember::getUserId, loginUserId)
            );
            if (currentMember == null) {
                throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "您已不在该群聊中，无法发送消息");
            }
        }
        //获取内容处理器，对不同消息进行一个字段校验并且转换成数据库表映射对象
        MessageContentHandler messageContentHandler = messageHandlerFactory.getHandler(sendMessageDto.getType());
        ImMessage imMessage = messageContentHandler.buildAndValidate(sendMessageDto);
        //进行消息入库以及更新会话中消息未读数
        this.save(imMessage);
        //进行会话消息更新，增加未读消息数
        imUserConversationMapper.update(
                null,
                new LambdaUpdateWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getConversationId, sendMessageDto.getConversationId())
                        // 发送者自己未读数归零，其他人原子 +1
                        .setSql("unread_message_count = CASE WHEN user_id = {0} THEN 0 ELSE COALESCE(unread_message_count, 0) + 1 END", loginUserId)
                        .set(ImUserConversation::getUpdateTime, imMessage.getCreateTime())
        );
        //更新会话表上一条消息记录id ，如果当前会话没有消息记录，或者当前消息记录id大于上一条消息记录id，才更新
        imConversationMapper.update(
                null,
                new LambdaUpdateWrapper<ImConversation>()
                        .eq(ImConversation::getId, sendMessageDto.getConversationId())
                        .and(w -> w.isNull(ImConversation::getLatestMessageId)
                                .or()
                                .lt(ImConversation::getLatestMessageId, imMessage.getId()))
                        .set(ImConversation::getLatestMessageId, imMessage.getId())
                        .set(ImConversation::getUpdateTime, imMessage.getCreateTime())
        );
        //计算发送者的 defaultName（群聊优先取群昵称，单聊或未设群昵称取账号昵称）
        ImUser sender = imUserMapper.selectById(loginUserId);
        if (ObjectUtils.isEmpty(sender)) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "发送者不存在");
        }
        //计算发送者的 defaultName（群聊优先取群昵称，单聊或未设群昵称取账号昵称）
        String defaultName = currentMember != null && StringUtils.hasText(currentMember.getNickname())
                ? currentMember.getNickname()
                : sender.getNickname();
        //组装返回给发送者自己的视图对象
        MessageVo messageVo = new MessageVo();
        BeanUtils.copyProperties(imMessage, messageVo);
        messageVo.setFromUserName(defaultName);
        messageVo.setFromUserAvatar(sender.getAvatar());
        //手动设置一下发送时间
        messageVo.setSendTime(imMessage.getCreateTime());
        //进行消息推送
        //把 defaultName 放进上下文，交给推送策略处理接收方的好友备注覆盖
        MessagePushContent messagePushContent = MessagePushContent.builder()
                .messageVo(messageVo)
                .targetId(sendMessageDto.getTargetId())
                .defaultName(defaultName)
                .build();
        MessagePushStrategy strategy = messagePushFactory.getStrategy(sendMessageDto.getConversationType());
        // 注册事务提交后的回调 ，确保消息推送在事务提交后执行
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            // 注册事务提交后的回调，确保消息推送在事务提交后执行
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        strategy.push(messagePushContent);
                        log.info("事务提交后消息推送成功, messageId={}", messageVo.getId());
                    } catch (Exception e) {
                        // 必须吞掉异常只打日志，防止影响已提交的发消息接口返回
                        log.error("事务提交后消息推送失败, messageId={}", messageVo.getId(), e);
                    }
                }
            });
        } else {
            // 兜底：如果方法未在事务中执行，直接推送（避免抛出 IllegalStateException）
            strategy.push(messagePushContent);
        }
        //返回给前端用户自己的消息VO
        return messageVo;
    }
}




