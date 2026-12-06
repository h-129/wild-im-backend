package cn.okcl.im.strategy.push;

import cn.okcl.im.model.vo.MessageVo;
import lombok.Builder;
import lombok.Data;

/**
 * 消息推送上下文对象
 */
@Data
@Builder
public class MessagePushContent {
    /**
     * 目标ID（单聊为对方userId，群聊为groupId）
     */
    private Long targetId;
    /**
     * 消息vo
     */
    private MessageVo messageVo;
    /**
     * 发送者默认展示名（单聊为发送者账号昵称，群聊为发送者群昵称，未设则降级为账号昵称）
     */
    private String defaultName;
}
