package cn.okcl.im.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConversationStatus {
    NORMAL("NORMAL", "正常"),
    MUTED("MUTED", "全员禁言"),       // 群聊常用：允许看记录，禁止普通成员发消息
    DISBANDED("DISBANDED", "已解散"), // 群聊解散：历史记录可读，不可再发消息
    BANNED("BANNED", "已封禁");// 违规风控：系统强制禁用
    private final String type;
    private final String message;
}
