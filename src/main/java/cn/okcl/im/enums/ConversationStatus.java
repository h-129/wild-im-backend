package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConversationStatus {
    NORMAL("NORMAL", "正常"),
    BANNED("BANNED", "已封禁"); // 系统风控封禁，单聊/群聊都适用
    @EnumValue
    @JsonValue
    private final String type;
    private final String message;
}
