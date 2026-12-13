package cn.okcl.im.model.dto;

import cn.okcl.im.enums.ConversationType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会话开启DTO
 */
@Data
public class ConversationOpenDto {
    /**
     * 目标用户ID
     * 1. 单聊：目标用户ID
     * 2. 群聊：群ID
     */
    @NotNull(message = "目标ID不能为空")
    private Long targetId;
    /**
     * 会话类型
     */
    @NotNull(message = "会话类型不能为空")
    private ConversationType conversationType;
}
