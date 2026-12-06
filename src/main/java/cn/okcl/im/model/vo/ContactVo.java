package cn.okcl.im.model.vo;

import lombok.Data;

/**
 * 联系人VO
 */
@Data
public class ContactVo {
    private Long id;
    private Long contactUserId;
    private String contactNickname;
    private String contactRemark;
    private String contactAvatar;
}
