package cn.okcl.im.model.vo;

import cn.okcl.im.enums.MessageType;
import lombok.Data;

import java.util.Date;

/**
 * 消息视图对象
 */
@Data
public class MessageVo {
    private Long id;                 // 消息ID
    private Long conversationId;     // 会话ID
    private Long fromUserId;         // 发送者ID
    private String fromUserName;     // 发送者展示名（备注 > 群昵称 > 昵称）
    private String fromUserAvatar;   // 发送者头像（会话列表场景可不查，为 null 不影响）
    private MessageType type; // 消息类型
    private String content;          // 消息内容
    private String fileName;         // 文件名
    private Long fileSize;           // 文件大小
    private String fileType;         // 文件拓展名类型
    private String fileUrl;          // 文件下载/访问地址
    private String thumbUrl;         // 缩略图Base64或地址
    private Integer duration;        // 语音/视频时长
    private String extra;            // 扩展信息
    private Date sendTime;           // 发送时间
}