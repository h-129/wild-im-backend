package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.vo.GroupVo;
import cn.okcl.im.service.ImGroupService;
import cn.okcl.im.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
    @GetMapping("/joined")
    public Result<List<GroupVo>> getJoinedGroupList() {
        Long loginUserId = UserHolder.getUserId();
        List<GroupVo> groupList = imGroupService.getJoinedGroupList(loginUserId);
        return Result.success(groupList);
    }
}
