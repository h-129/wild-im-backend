package cn.okcl.im.service.impl;


import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.mapper.ImContactMapper;
import cn.okcl.im.mapper.ImMessageMapper;
import cn.okcl.im.mapper.ImUserConversationMapper;
import cn.okcl.im.mapper.ImUserMapper;
import cn.okcl.im.model.dto.MessageQueryDto;
import cn.okcl.im.model.entity.ImContact;
import cn.okcl.im.model.entity.ImMessage;
import cn.okcl.im.model.entity.ImUser;
import cn.okcl.im.model.entity.ImUserConversation;
import cn.okcl.im.model.vo.MessageVo;
import cn.okcl.im.service.ImMessageService;
import cn.okcl.im.utils.UserHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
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
@Service
@AllArgsConstructor
public class ImMessageServiceImpl extends ServiceImpl<ImMessageMapper, ImMessage> implements ImMessageService {
    private final ImUserConversationMapper imUserConversationMapper;
    private final ImUserMapper imUserMapper;
    private final ImContactMapper imContactMapper;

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
            groupNickMap = imUserConversationMapper.selectList(
                            new LambdaQueryWrapper<ImUserConversation>()
                                    .eq(ImUserConversation::getConversationId, messageQueryDto.getConversationId())
                                    .in(ImUserConversation::getUserId, senderIds)
                    ).stream()
                    .filter(uc -> StringUtils.hasText(uc.getNickname()))
                    .collect(Collectors.toMap(ImUserConversation::getUserId, ImUserConversation::getNickname, (a, b) -> a));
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
}




