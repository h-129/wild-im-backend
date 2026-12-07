package cn.okcl.im.model.vo;

import cn.okcl.im.enums.GroupMemberRole;
import cn.okcl.im.enums.GroupStatus;
import lombok.Data;

import java.util.Date;

/**
 * 群组vo
 */
@Data
public class GroupVo {
    /**
     * 群组ID
     */
    private Long id;

    /**
     * 关联的群聊会话ID（点击群聊发消息时直接跳转用）
     */
    private Long conversationId;

    /**
     * 群原始名称
     */
    private String name;

    /**
     * 当前用户对该群的备注
     */
    private String remark;

    /**
     * 前端列表最终展示名称（优先展示群备注，无备注则展示群名称）
     */
    private String displayName;

    /**
     * 群头像
     */
    private String avatar;

    /**
     * 群公告
     */
    private String notice;

    /**
     * 群状态
     */
    private GroupStatus status;

    /**
     * 当前用户在群内的角色 (OWNER / ADMIN / MEMBER)
     */
    private GroupMemberRole role;

    /**
     * 群成员总人数
     */
    private Integer memberCount;

    /**
     * 当前用户入群时间
     */
    private Date joinTime;
}
