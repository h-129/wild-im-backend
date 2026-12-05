package cn.okcl.im.strategy.push.impl;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.strategy.push.MessagePushContent;
import cn.okcl.im.strategy.push.MessagePushStrategy;
import org.springframework.stereotype.Component;

/**
 * 单聊消息推送策略
 */
@Component
public class SingleMessagePushStrategy implements MessagePushStrategy {
    /**
     * 获取支持的会话类型
     *
     * @return 支持的会话类型
     */
    @Override
    public ConversationType getSupportType() {
        return ConversationType.SINGLE;
    }

    /**
     * 推送消息
     *
     * @param messagePushContent 消息推送上下文对象
     */
    @Override
    public void push(MessagePushContent messagePushContent) {
        // 实现单聊消息推送逻辑
    }
}
