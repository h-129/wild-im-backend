package cn.okcl.im.enums;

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
    private final String type;
    private final String message;
}
