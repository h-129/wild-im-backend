package cn.okcl.im.model.vo;

import cn.okcl.im.enums.GroupMemberRole;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 群组详情vo 包含群成员预览列表
 */
@Data
public class GroupDetailVo {
    private Long id;
    private String name;
    private String avatar;
    private Integer memberCount;
    private String notice;
    private String myGroupNickname; //当前用户在群内的昵称
    private GroupMemberRole myRole; // 当前登录人在本群的角色
    private String ownerName; //群主名称
    private List<GroupMemberVo> previewMembers; //群成员预览列表
    private Date createTime; //创建时间
}
