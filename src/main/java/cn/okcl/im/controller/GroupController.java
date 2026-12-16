package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.vo.GroupDetailVo;
import cn.okcl.im.model.vo.GroupVo;
import cn.okcl.im.service.ImGroupService;
import cn.okcl.im.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 群组控制器
 */
@RestController
@RequestMapping("/group")
@RequiredArgsConstructor
public class GroupController {
    private final ImGroupService imGroupService;

    /**
     * 获取用户加入的群组列表
     *
     * @return 群组列表
     */
    @GetMapping("/list")
    public Result<List<GroupVo>> getJoinedGroupList() {
        Long loginUserId = UserHolder.getUserId();
        List<GroupVo> groupList = imGroupService.getJoinedGroupList(loginUserId);
        return Result.success(groupList);
    }

    /**
     * 获取群组详情
     *
     * @param id 群组ID
     * @return 群组详情
     */
    @GetMapping("/detail/{id}")
    public Result<GroupDetailVo> getGroupDetail(@PathVariable Long id) {
        GroupDetailVo groupDetailVo = imGroupService.getGroupDetail(id);
        return Result.success(groupDetailVo);
    }
}
