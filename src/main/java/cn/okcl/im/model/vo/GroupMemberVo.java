package cn.okcl.im.model.vo;

import cn.okcl.im.enums.GroupMemberRole;
import lombok.Data;

/**
 * 群成员vo
 */
@Data
public class GroupMemberVo {
    private Long userId;
    private String nickname;
    private String avatar;
    private GroupMemberRole role;
}
