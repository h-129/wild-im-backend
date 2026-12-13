package cn.okcl.im.service.impl;


import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.enums.UserConversationStatus;
import cn.okcl.im.exception.BusinessException;
import cn.okcl.im.mapper.*;
import cn.okcl.im.model.dto.ConversationOpenDto;
import cn.okcl.im.model.entity.*;
import cn.okcl.im.model.vo.ConversationVo;
import cn.okcl.im.model.vo.MessageVo;
import cn.okcl.im.service.ImConversationService;
import cn.okcl.im.utils.UserHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 20846
 * @description 针对表【im_conversation(会话表)】的数据库操作Service实现
 * @createDate 2026-11-09 00:02:08
 */
@Service
@AllArgsConstructor
public class ImConversationServiceImpl extends ServiceImpl<ImConversationMapper, ImConversation> implements ImConversationService {
    private final ImUserConversationMapper imUserConversationMapper;
    private final ImMessageMapper imMessageMapper;
    private final ImUserMapper imUserMapper;
    private final ImContactMapper imContactMapper;
    private final ImGroupMapper imGroupMapper;
    private final ImGroupMemberMapper imGroupMemberMapper;
    private final ImConversationMapper imConversationMapper;

    /**
     * 获取所有会话
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    @Override
    public List<ConversationVo> getAllConversation(Long userId) {
        if (userId == null || userId == 0) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "用户ID不能为空");
        }
        //查询用户未隐藏的会话列表
        LambdaQueryWrapper<ImUserConversation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ImUserConversation::getUserId, userId);
        queryWrapper.ne(ImUserConversation::getStatus, UserConversationStatus.HIDDEN);
        //根据当前登录用户id查询对应的用户会话表
        List<ImUserConversation> ucList = imUserConversationMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(ucList)) {
            return Collections.emptyList();
        }
        //提取出各类id，用于后续批量查询
        //1.会话id
        List<Long> convIds = ucList.stream()
                .map(ImUserConversation::getConversationId)
                .toList();
        //2.单聊用户id 先过滤出单聊用户会话
        List<Long> singleTargetUserIds = ucList.stream()
                .filter(uc -> uc.getConversationType().equals(ConversationType.SINGLE))
                .map(ImUserConversation::getTargetId)
                .distinct() //去重
                .toList();
        //3.群聊群id
        List<Long> groupIds = ucList.stream()
                .filter(uc -> uc.getConversationType() == ConversationType.GROUP)
                .map(ImUserConversation::getTargetId)
                .distinct()
                .toList();
        //批量查询会话主表信息 (im_conversation)
        Map<Long, ImConversation> convMap = this.listByIds(convIds).stream()
                .collect(Collectors.toMap(ImConversation::getId, Function.identity()));
        //批量查询最新消息 (im_message)
        List<Long> latestMsgIds = convMap.values().stream()
                .map(ImConversation::getLatestMessageId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, ImMessage> msgMap = CollectionUtils.isEmpty(latestMsgIds)
                ? Collections.emptyMap()
                : imMessageMapper.selectByIds(latestMsgIds).stream()
                .collect(Collectors.toMap(ImMessage::getId, Function.identity()));
        // 批量查用户信息（合并：单聊对方ID + 最新消息发送者ID，一次查完）
        Set<Long> allUserIds = new HashSet<>(singleTargetUserIds);
        //再把“最新消息的发送者 ID”也放进去（群聊里发最后一条消息的人，可能不在单聊列表里）
        msgMap.values().forEach(m -> allUserIds.add(m.getFromUserId()));
        //一次性把所有涉及到的用户全查出来，转成 Map<用户ID, 用户对象>
        Map<Long, ImUser> userMap = CollectionUtils.isEmpty(allUserIds)
                ? Collections.emptyMap()
                : imUserMapper.selectByIds(allUserIds).stream()
                .collect(Collectors.toMap(ImUser::getId, Function.identity()));
        // 批量查好友备注 (im_contact)
        Map<Long, ImContact> contactMap = CollectionUtils.isEmpty(singleTargetUserIds)
                ? Collections.emptyMap()
                : imContactMapper.selectList(
                new LambdaQueryWrapper<ImContact>()
                        .eq(ImContact::getUserId, userId)
                        .in(ImContact::getContactUserId, singleTargetUserIds)
        ).stream().collect(Collectors.toMap(ImContact::getContactUserId, Function.identity(), (a, b) -> a));

        // 批量查群信息 & 用户的群备注 & 统计群有效成员数
        Map<Long, ImGroup> groupMap = CollectionUtils.isEmpty(groupIds)
                ? Collections.emptyMap()
                : imGroupMapper.selectByIds(groupIds).stream()
                .collect(Collectors.toMap(ImGroup::getId, Function.identity()));
        Map<Long, String> groupRemarkMap = CollectionUtils.isEmpty(groupIds)
                ? Collections.emptyMap()
                : imGroupMemberMapper.selectList(
                        new LambdaQueryWrapper<ImGroupMember>()
                                .select(ImGroupMember::getGroupId, ImGroupMember::getRemark)
                                .eq(ImGroupMember::getUserId, userId)
                                .in(ImGroupMember::getGroupId, groupIds)
                ).stream()
                .filter(gm -> StringUtils.hasText(gm.getRemark()))
                .collect(Collectors.toMap(ImGroupMember::getGroupId, ImGroupMember::getRemark, (a, b) -> a));
        Map<Long, Integer> groupMemberCountMap = countGroupMembers(groupIds);
        // 组装 ConversationVo 列表
        List<ConversationVo> voList = new ArrayList<>(ucList.size());
        for (ImUserConversation uc : ucList) {
            ImConversation conv = convMap.get(uc.getConversationId());
            if (conv == null) {
                continue;
            }

            ConversationVo vo = new ConversationVo();
            vo.setId(conv.getId());
            vo.setType(conv.getType());
            vo.setStatus(conv.getStatus());
            vo.setUserId(userId);
            vo.setTargetId(uc.getTargetId());
            vo.setUnreadMessageCount(uc.getUnreadMessageCount());

            // 组装展示名称与头像
            if (conv.getType() == ConversationType.SINGLE) {
                ImUser targetUser = userMap.get(uc.getTargetId());
                ImContact contact = contactMap.get(uc.getTargetId());
                // 优先级：好友备注 > 用户昵称
                String title = (contact != null && StringUtils.hasText(contact.getRemark()))
                        ? contact.getRemark()
                        : (targetUser != null ? targetUser.getNickname() : "未知用户");
                vo.setTitle(title);
                vo.setAvatar(targetUser != null ? targetUser.getAvatar() : null);
            } else {
                ImGroup group = groupMap.get(uc.getTargetId());
                String groupRemark = groupRemarkMap.get(uc.getTargetId());
                // 优先级：用户给群设的备注 > 群名称
                String title = StringUtils.hasText(groupRemark)
                        ? groupRemark
                        : (group != null ? group.getName() : "未知群聊");
                vo.setTitle(title);
                vo.setAvatar(group != null ? group.getAvatar() : null);
                vo.setGroupMemberCount(groupMemberCountMap.getOrDefault(uc.getTargetId(), 0));
            }

            //  组装最新消息
            if (conv.getLatestMessageId() != null) {
                ImMessage latestMsg = msgMap.get(conv.getLatestMessageId());
                if (latestMsg != null) {
                    vo.setLatestMessage(buildMessageVo(latestMsg, userMap.get(latestMsg.getFromUserId())));
                }
            }

            voList.add(vo);
        }

        //  按最新消息时间倒序排列（没消息的会话用会话更新时间兜底）
        voList.sort((a, b) -> {
            Date timeA = a.getLatestMessage() != null
                    ? a.getLatestMessage().getSendTime()
                    : convMap.get(a.getId()).getUpdateTime();
            Date timeB = b.getLatestMessage() != null
                    ? b.getLatestMessage().getSendTime()
                    : convMap.get(b.getId()).getUpdateTime();
            return timeB.compareTo(timeA);
        });

        return voList;
    }

    /**
     * 开启会话
     *
     * @param conversationOpenDto 会话开启DTO
     * @return 会话ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long openConversation(ConversationOpenDto conversationOpenDto) {
        Long loginUserId = UserHolder.getUserId();
        Long targetId = conversationOpenDto.getTargetId();
        ConversationType conversationType = conversationOpenDto.getConversationType();
        if (conversationType == ConversationType.SINGLE && loginUserId.equals(targetId)) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "不能与自己开启会话");
        }
        //先查询当前用户的会话记录
        ImUserConversation myCon = imUserConversationMapper.selectOne(
                new LambdaQueryWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getUserId, loginUserId)
                        .eq(ImUserConversation::getTargetId, targetId)
                        .eq(ImUserConversation::getConversationType, conversationType)
        );
        //如果存在会话记录，直接返回会话ID并且更新会话状态为NORMAL
        if (myCon != null) {
            if (UserConversationStatus.HIDDEN.equals(myCon.getStatus())) {
                myCon.setStatus(UserConversationStatus.NORMAL);
                imUserConversationMapper.updateById(myCon);
            }
            return myCon.getConversationId();
        }
        try {
            //不存在按照会话类型创建会话
            if (conversationType == ConversationType.SINGLE) {
                return initSingleConversation(loginUserId, targetId);
            } else if (conversationType == ConversationType.GROUP) {
                return initGroupConversation(loginUserId, targetId);
            }
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "会话类型错误");
        } catch (DuplicateKeyException e) {
            //并发兜底，唯一索引拦截后直接重查
            ImUserConversation existCon = imUserConversationMapper.selectOne(
                    new LambdaQueryWrapper<ImUserConversation>()
                            .eq(ImUserConversation::getUserId, loginUserId)
                            .eq(ImUserConversation::getTargetId, targetId)
                            .eq(ImUserConversation::getConversationType, conversationType)
            );
            if (existCon != null) {
                return existCon.getConversationId();
            }
            throw e;
        }
    }

    /**
     * 统计每个群聊的有效成员数量
     */
    private Map<Long, Integer> countGroupMembers(List<Long> groupIds) {
        if (CollectionUtils.isEmpty(groupIds)) {
            return Collections.emptyMap();
        }
        List<ImGroupMember> members = imGroupMemberMapper.selectList(
                new LambdaQueryWrapper<ImGroupMember>()
                        .select(ImGroupMember::getGroupId)
                        .in(ImGroupMember::getGroupId, groupIds)
        );
        return members.stream().collect(Collectors.groupingBy(
                ImGroupMember::getGroupId,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
        ));
    }

    /**
     * 组装 MessageVo
     */
    private MessageVo buildMessageVo(ImMessage msg, ImUser sender) {
        MessageVo vo = new MessageVo();
        BeanUtils.copyProperties(msg, vo);
        vo.setFromUserName(sender != null ? sender.getNickname() : "未知用户");
        vo.setFromUserAvatar(sender != null ? sender.getAvatar() : null);
        vo.setSendTime(msg.getCreateTime());
        return vo;
    }

    /**
     * 初始化单聊会话
     *
     * @param loginUserId 登录用户ID
     * @param targetId    目标用户ID
     * @return 会话ID(会话表conversation_id)
     */
    private Long initSingleConversation(Long loginUserId, Long targetId) {
        //校验两人是否为好友关系
        Long contactCount = imContactMapper.selectCount(
                new LambdaQueryWrapper<ImContact>()
                        .eq(ImContact::getUserId, loginUserId)
                        .eq(ImContact::getContactUserId, targetId)
        );
        if (contactCount == 0) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "两人不是好友关系");
        }
        //查一下对方是否已有该条会话记录(防止重复创建会话记录)
        ImUserConversation peerConv = imUserConversationMapper.selectOne(
                new LambdaQueryWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getUserId, targetId)
                        .eq(ImUserConversation::getConversationType, ConversationType.SINGLE)
                        .eq(ImUserConversation::getTargetId, loginUserId)
        );
        Long conversationId;
        if (peerConv != null) {
            //复用对方的会话Id,让自己这边的会话状态为NORMAL
            conversationId = peerConv.getConversationId();
            insertUserConversation(loginUserId, conversationId, ConversationType.SINGLE, targetId, UserConversationStatus.NORMAL);
        } else {
            //双方从来没有聊过,创建新的会话记录,先建立会话主表再建立用户关联会话记录
            ImConversation imConversation = new ImConversation();
            imConversation.setType(ConversationType.SINGLE);
            imConversationMapper.insert(imConversation);
            conversationId = imConversation.getId();
            //自己的设为NORMAL对方设为HIDDEN
            insertUserConversation(loginUserId, conversationId, ConversationType.SINGLE, targetId, UserConversationStatus.NORMAL);
            insertUserConversation(targetId, conversationId, ConversationType.SINGLE, loginUserId, UserConversationStatus.HIDDEN);
        }
        return conversationId;
    }

    /**
     * 初始化群聊会话
     *
     * @param loginUserId 登录用户ID
     * @param groupId     群ID
     * @return 会话ID(会话表conversation_id)
     */
    private Long initGroupConversation(Long loginUserId, Long groupId) {
        //校验群状态是否正常
        ImGroup imGroup = imGroupMapper.selectById(groupId);
        if (imGroup == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "群不存在或已解散");
        }
        //校验当前用户是否在群里
        Long memberCount = imGroupMemberMapper.selectCount(
                new LambdaQueryWrapper<ImGroupMember>()
                        .eq(ImGroupMember::getUserId, loginUserId)
                        .eq(ImGroupMember::getGroupId, groupId)
        );
        if (memberCount == 0) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "你已不在群聊中");
        }
        // 从 im_user_conversation 查任意一位同群成员的会话ID直接复用
        ImUserConversation anyMemberConv = imUserConversationMapper.selectOne(
                new LambdaQueryWrapper<ImUserConversation>()
                        .eq(ImUserConversation::getConversationType, ConversationType.GROUP)
                        .eq(ImUserConversation::getTargetId, groupId)
                        .last("LIMIT 1")
        );
        Long conversationId;
        if (anyMemberConv != null) {
            conversationId = anyMemberConv.getConversationId();
        } else {
            //兜底,创建新的会话记录,先建立会话主表再建立用户关联会话记录
            ImConversation newConv = new ImConversation();
            newConv.setType(ConversationType.GROUP);
            imConversationMapper.insert(newConv);
            conversationId = newConv.getId();
        }
        //给当前登录用户补一条会话记录,状态为NORMAL,未读消息数为0
        insertUserConversation(loginUserId, conversationId, ConversationType.GROUP, groupId, UserConversationStatus.NORMAL);
        return conversationId;
    }

    //插入用户会话记录
    private void insertUserConversation(Long userId, Long conversationId,
                                        ConversationType type, Long targetId, UserConversationStatus status) {
        ImUserConversation uc = new ImUserConversation();
        uc.setUserId(userId);
        uc.setConversationId(conversationId);
        uc.setConversationType(type);
        uc.setTargetId(targetId);
        uc.setStatus(status);
        uc.setUnreadMessageCount(0);
        imUserConversationMapper.insert(uc);
    }
}
