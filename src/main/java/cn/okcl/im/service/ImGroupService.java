package cn.okcl.im.service;


import cn.okcl.im.model.entity.ImGroup;
import cn.okcl.im.model.vo.GroupDetailVo;
import cn.okcl.im.model.vo.GroupVo;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;

/**
 * @author 20846
 * @description 针对表【im_group(群组表)】的数据库操作Service
 * @createDate 2026-11-09 00:02:08
 */
public interface ImGroupService extends IService<ImGroup> {
    /**
     * 获取用户加入的群组列表
     *
     * @param loginUserId 登录用户ID
     * @return 群组列表
     */
    List<GroupVo> getJoinedGroupList(Long loginUserId);

    /**
     * 获取群组详情
     *
     * @param id 群组ID
     * @return 群组详情
     */
    GroupDetailVo getGroupDetail(Long id);
}
