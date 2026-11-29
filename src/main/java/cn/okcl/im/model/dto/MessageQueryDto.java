package cn.okcl.im.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 消息查询DTO
 */
@Data
public class MessageQueryDto {
    /**
     * 会话ID（必填）
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 游标：上一页最旧那条消息的ID（首次拉取不传）
     */
    private Long lastMessageId;

    /**
     * 每次拉取条数，默认 20，最大 50
     */
    @Min(value = 1, message = "拉取条数不能小于1")
    @Max(value = 50, message = "单次最多拉取50条")
    private Integer size = 20;
}
