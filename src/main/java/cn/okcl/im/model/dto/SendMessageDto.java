package cn.okcl.im.model.dto;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.enums.MessageType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发送消息DTO
 */
@Data
public class SendMessageDto {
    /**
     * 发送者ID（后端从登录上下文强制覆盖，不信任前端入参）
     */
    private Long fromUserId;

    /**
     * 会话ID
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 目标ID（单聊为对方 userId，群聊为 groupId）
     */
    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    /**
     * 会话类型：SINGLE / GROUP
     */
    @NotNull(message = "会话类型不能为空")
    private ConversationType conversationType;

    /**
     * 消息类型：TEXT / FILE / IMAGE / VOICE / VIDEO
     */
    @NotNull(message = "消息类型不能为空")
    private MessageType type;

    /**
     * 文本消息内容（TEXT 必填）
     */
    private String content;

    /**
     * 媒体/文件通用字段（FILE / IMAGE / VOICE / VIDEO 按需传递）
     */
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileUrl;

    /**
     * 图片/视频缩略图或封面图 URL
     */
    private String thumbUrl;

    /**
     * 语音/视频时长（单位：秒）
     */
    private Integer duration;

    /**
     * 扩展字段（JSON 字符串）
     */
    private String extra;
}
