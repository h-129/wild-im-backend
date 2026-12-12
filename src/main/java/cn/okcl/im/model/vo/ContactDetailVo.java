package cn.okcl.im.model.vo;

import cn.okcl.im.enums.ContactStatus;
import lombok.Data;

import java.util.Date;

/**
 * 联系人详情VO
 * 用于显示联系人详情
 */
@Data
public class ContactDetailVo {
    /**
     * 联系人ID
     */
    private Long id;
    /**
     * 账号
     */
    private String username;
    /**
     * 真实姓名
     */
    private String realName;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 个性签名
     */
    private String motto;
    /**
     * 性别 (0:未知, 1:男, 2:女)
     */
    private Integer sex;
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 国家
     */
    private String country;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 地址
     */
    private String address;
    /**
     * 状态 (DEFAULT:正常, BLACK:拉黑)
     */
    private ContactStatus status;
    /**
     * 联系人备注
     */
    private String remark;
    /**
     * 创建时间
     */
    private Date createTime;
}
