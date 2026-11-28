package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum SystemMessageType {
    FRIEND_REQUEST("FRIEND_REQUEST", "好友申请"),
    GROUP_INVITE("GROUP_INVITE", "入群邀请"),
    GROUP_APPLY("GROUP_APPLY", "加群申请"),
    SYSTEM_NOTICE("SYSTEM_NOTICE", "系统通知");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
