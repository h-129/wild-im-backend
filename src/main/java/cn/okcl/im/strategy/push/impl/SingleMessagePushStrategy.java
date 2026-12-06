package cn.okcl.im.strategy.push.impl;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.strategy.push.AbstractMessagePushStrategy;
import cn.okcl.im.strategy.push.MessagePushContent;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 单聊消息推送策略
 */
@Component
public class SingleMessagePushStrategy extends AbstractMessagePushStrategy {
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
     * 解析接收者ID列表
     *
     * @param messagePushContent 消息推送上下文对象
     * @return 接收者ID列表
     */
    @Override
    protected List<Long> resolveReceiverIds(MessagePushContent messagePushContent) {
        //单聊，接收者ID就是目标ID
        if (messagePushContent.getTargetId() == null) {
            return Collections.emptyList();
        }
        return List.of(messagePushContent.getTargetId());
    }
}
