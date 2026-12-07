package cn.okcl.im.model.entity;

import cn.okcl.im.enums.GroupMemberRole;
import cn.okcl.im.enums.GroupMemberStatus;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 群成员关联表
 *
 * @TableName im_group_member
 */
@TableName(value = "im_group_member")
@Data
public class ImGroupMember implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 群组ID (关联 im_group.id)
     */
    private Long groupId;
    /**
     * 用户ID (关联 im_user.id)
     */
    private Long userId;
    /**
     * 成员角色 (MEMBER:普通成员, ADMIN:管理员, OWNER:群主)
     */
    private GroupMemberRole role;
    /**
     * 用户在群中的昵称
     */
    private String nickname;
    /**
     * 用户对该群的备注
     */
    private String remark;
    /**
     * 成员状态 (NORMAL:正常, MUTED:单人禁言)
     */
    private GroupMemberStatus status;
    /**
     * 入群时间
     */
    private Date joinTime;
    /**
     * 逻辑删除标识 (0:在群, 大于0:已退群/被踢，值为id)
     */
    private Long isDeleted;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
}