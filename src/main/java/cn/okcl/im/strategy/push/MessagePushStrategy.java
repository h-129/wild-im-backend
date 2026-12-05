package cn.okcl.im.strategy.push;

import cn.okcl.im.enums.ConversationType;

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
     * @param messagePushContent 消息推送上下文对象
     */
    void push(MessagePushContent messagePushContent);
}
