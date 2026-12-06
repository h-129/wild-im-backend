package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会话类型枚举
 */
@Getter
@AllArgsConstructor
public enum ConversationType {
    SINGLE("SINGLE", "单聊"),
    GROUP("GROUP", "群聊");
    @EnumValue
    @JsonValue
    private final String type;
    private final String message;
}
