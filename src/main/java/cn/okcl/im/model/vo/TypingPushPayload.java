package cn.okcl.im.model.vo;

import lombok.Data;

/**
 * 正在输入消息VO
 */
@Data
public class TypingPushPayload {
    /**
     * 会话ID
     */
    private Long conversationId;
    /**
     * 发送者ID
     */
    private Long fromUserId;
}
