package cn.okcl.im.strategy.push.impl;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.model.vo.MessageVo;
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
     * @param targetId  目标ID（单聊为对方userId，群聊为groupId）
     * @param messageVo 消息vo
     */
    @Override
    public void push(Long targetId, MessageVo messageVo) {
        // 实现单聊消息推送逻辑
    }
}
