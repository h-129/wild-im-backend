package cn.okcl.im.strategy.push;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.model.vo.MessageVo;

/**
 * 消息推送策略接口
 */
public interface MessagePushStrategy {
    /**
     * 获取支持的会话类型
     *
     * @return 支持的会话类型
     */
    ConversationType getSupportType();

    /**
     * 推送消息
     *
     * @param targetId  目标ID（单聊为对方userId，群聊为groupId）
     * @param messageVo 消息vo
     */
    void push(Long targetId, MessageVo messageVo);
}
