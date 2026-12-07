package cn.okcl.im.service.impl;


import cn.okcl.im.enums.GroupStatus;
import cn.okcl.im.mapper.ImGroupMapper;
import cn.okcl.im.mapper.ImGroupMemberMapper;
import cn.okcl.im.model.entity.ImGroup;
import cn.okcl.im.model.entity.ImGroupMember;
import cn.okcl.im.model.vo.GroupVo;
import cn.okcl.im.service.ImGroupService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
}




