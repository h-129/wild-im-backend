package cn.okcl.im.model.dto;

import lombok.Data;

/**
 * 正在输入消息DTO
 */
@Data
public class TypingSendPayload {
    /**
     * 会话ID
     */
    private Long conversationId;
    /**
     * 目标ID(仅限单聊会话)
     */
    private Long targetId;
}
