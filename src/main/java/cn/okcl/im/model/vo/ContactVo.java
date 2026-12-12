package cn.okcl.im.model.vo;

import lombok.Data;

/**
 * 联系人VO
 * 用于显示联系人列表
 */
@Data
public class ContactVo {
    /**
     * 对方的用户ID（主业务ID，前端列表渲染、跳转详情、发起聊天统一用这个）
     */
    private Long id;

    /**
     * 联系人关系表主键ID（备用，通常用不到）
     */
    private Long contactId;

    /**
     * 对方昵称
     */
    private String contactNickname;

    /**
     * 我给对方的备注
     */
    private String contactRemark;

    /**
     * 对方头像
     */
    private String contactAvatar;
}
