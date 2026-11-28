package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum UserConversationStatus {
    NORMAL("NORMAL", "正常"),
    HIDDEN("HIDDEN", "已隐藏"),
    EXITED("EXITED", "已退出"),
    BLOCKED("BLOCKED", "已拉黑");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
