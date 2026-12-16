package cn.okcl.im.service.impl;


import cn.okcl.im.enums.GroupStatus;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.exception.BusinessException;
import cn.okcl.im.mapper.ImGroupMapper;
import cn.okcl.im.mapper.ImGroupMemberMapper;
import cn.okcl.im.mapper.ImUserMapper;
import cn.okcl.im.model.entity.ImGroup;
import cn.okcl.im.model.entity.ImGroupMember;
import cn.okcl.im.model.entity.ImUser;
import cn.okcl.im.model.vo.GroupDetailVo;
import cn.okcl.im.model.vo.GroupMemberVo;
import cn.okcl.im.model.vo.GroupVo;
import cn.okcl.im.service.ImGroupService;
import cn.okcl.im.utils.UserHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 20846
 * @description 针对表【im_group(群组表)】的数据库操作Service实现
 * @createDate 2026-11-09 00:02:08
 */
@Service
@RequiredArgsConstructor
public class ImGroupServiceImpl extends ServiceImpl<ImGroupMapper, ImGroup> implements ImGroupService {
    private final ImGroupMemberMapper imGroupMemberMapper;
    private final ImGroupMapper imGroupMapper;
    private final ImUserMapper imUserMapper;

    /**
     * 获取用户加入的群组列表
     *
     * @param loginUserId 登录用户ID
     * @return 群组列表
     */
    @Override
    public List<GroupVo> getJoinedGroupList(Long loginUserId) {
        // 查询用户加入的群组并且按照入群时间进行排序
        List<ImGroupMember> imGroupMembers = imGroupMemberMapper.selectList(
                new LambdaQueryWrapper<ImGroupMember>()
                        .eq(ImGroupMember::getUserId, loginUserId)
                        .orderByDesc(ImGroupMember::getJoinTime)
        );
        if (ObjectUtils.isEmpty(imGroupMembers)) {
            return Collections.emptyList();
        }
        //查询群关联的群组ID
        List<Long> groupIds = imGroupMembers.stream()
                .map(ImGroupMember::getGroupId)
                .distinct()
                .toList();
        //查询主表并且以群id为key，群组信息为value
        Map<Long, ImGroup> groupMap = this.list(
                new LambdaQueryWrapper<ImGroup>()
                        .in(ImGroup::getId, groupIds)
                        //排除已解散的群
                        .ne(ImGroup::getStatus, GroupStatus.DISBANDED)
        ).stream().collect(Collectors.toMap(ImGroup::getId, Function.identity()));
        if (groupMap.isEmpty()) {
            return Collections.emptyList();
        }
        //批量统计每个群的成员数量以群id为key，成员数量为value
        Map<Long, Integer> memberCountMap = imGroupMemberMapper.selectList(
                        new LambdaQueryWrapper<ImGroupMember>()
                                //只查询群组ID
                                .select(ImGroupMember::getGroupId)
                                //查询所有群的成员数量
                                .in(ImGroupMember::getGroupId, groupMap.keySet())
                ).stream()
                .collect(Collectors.groupingBy(
                        ImGroupMember::getGroupId,
                        //将每一个群的成员当作1来进行数量累加
                        Collectors.summingInt(m -> 1)
                ));
        //构建返回GroupVo列表
        List<GroupVo> groupVos = new ArrayList<>(groupMap.size());
        imGroupMembers.forEach(imGroupMember -> {
            //获取对应用户加入的群组的信息
            ImGroup group = groupMap.get(imGroupMember.getGroupId());
            if (group == null) {
                return;
            }
            GroupVo groupVo = new GroupVo();
            BeanUtils.copyProperties(group, groupVo);
            groupVo.setRemark(imGroupMember.getRemark());//用户给群组的备注名称
            groupVo.setMemberCount(memberCountMap.get(imGroupMember.getGroupId()));
            groupVo.setDisplayName(StringUtils.hasText(imGroupMember.getRemark()) ? imGroupMember.getRemark() : group.getName());//群组名称
            groupVo.setJoinTime(imGroupMember.getJoinTime());//入群时间
            groupVos.add(groupVo);
        });
        return groupVos;
    }

    /**
     * 获取群组详情
     *
     * @param id 群组ID
     * @return 群组详情
     */
    @Override
    public GroupDetailVo getGroupDetail(Long id) {
        if (id == null || id <= 0L) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "群组ID不能为空");
        }
        // 1. 查询群组信息
        ImGroup imGroup = imGroupMapper.selectById(id);
        if (imGroup == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "群组不存在");
        }

        // 2. 校验当前用户是否在群内，并获取其群内昵称
        Long loginUserId = UserHolder.getUserId();
        ImGroupMember myMember = imGroupMemberMapper.selectOne(
                new LambdaQueryWrapper<ImGroupMember>()
                        .eq(ImGroupMember::getGroupId, id)
                        .eq(ImGroupMember::getUserId, loginUserId)
        );
        if (myMember == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "你已不在该群聊中");
        }

        // 3. 查询群总人数 & 前 9 名预览成员（群主 -> 管理员 -> 普通成员）
        Long totalCount = imGroupMemberMapper.selectCount(
                new LambdaQueryWrapper<ImGroupMember>()
                        .eq(ImGroupMember::getGroupId, id)
        );
        List<ImGroupMember> imGroupMembers = imGroupMemberMapper.selectList(
                new LambdaQueryWrapper<ImGroupMember>()
                        .eq(ImGroupMember::getGroupId, id)
                        .last("ORDER BY CASE role " +
                                "WHEN 'OWNER' THEN 1 " +
                                "WHEN 'ADMIN' THEN 2 " +
                                "ELSE 3 END ASC, create_time ASC LIMIT 9")
        );

        // 4. 一次性批量查询预览成员的用户信息（消除 N+1 查询）
        Set<Long> userIds = imGroupMembers.stream()
                .map(ImGroupMember::getUserId)
                .collect(Collectors.toSet());
        if (imGroup.getCreateUserId() != null) {
            userIds.add(imGroup.getCreateUserId());
        }
        Map<Long, ImUser> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : imUserMapper.selectByIds(userIds).stream()
                .collect(Collectors.toMap(ImUser::getId, Function.identity()));

        // 5. 构建 GroupDetailVo
        GroupDetailVo groupDetailVo = new GroupDetailVo();
        BeanUtils.copyProperties(imGroup, groupDetailVo);
        groupDetailVo.setMemberCount(totalCount.intValue());
        groupDetailVo.setMyGroupNickname(myMember.getNickname());
        groupDetailVo.setMyRole(myMember.getRole());
        // SQL 已保证 OWNER 排在第一位，直接取第 0 条即可
        ImUser ownerUser = userMap.get(imGroupMembers.get(0).getUserId());
        groupDetailVo.setOwnerName(ownerUser != null ? ownerUser.getNickname() : "未知用户");
        // 6. 组装前 9 名成员预览列表
        List<GroupMemberVo> previewMembers = imGroupMembers.stream().map(member -> {
            GroupMemberVo vo = new GroupMemberVo();
            BeanUtils.copyProperties(member, vo);
            ImUser user = userMap.get(member.getUserId());
            if (user != null) {
                if (!StringUtils.hasText(member.getNickname())) {
                    vo.setNickname(user.getNickname());
                }
                vo.setAvatar(user.getAvatar());
            } else if (!StringUtils.hasText(member.getNickname())) {
                vo.setNickname("已注销用户");
            }
            return vo;
        }).collect(Collectors.toList());

        groupDetailVo.setPreviewMembers(previewMembers);
        return groupDetailVo;
    }

}




