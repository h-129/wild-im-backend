package cn.okcl.im.strategy.push.impl;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.mapper.ImUserConversationMapper;
import cn.okcl.im.model.entity.ImUserConversation;
import cn.okcl.im.strategy.push.AbstractMessagePushStrategy;
import cn.okcl.im.strategy.push.MessagePushContent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 群聊消息推送策略
 */
@Component
@RequiredArgsConstructor
public class GroupMessagePushStrategy extends AbstractMessagePushStrategy {
    private final ImUserConversationMapper imUserConversationMapper;

    /**
     * 获取支持的会话类型
     *
     * @return 支持的会话类型
     */
    @Override
    public ConversationType getSupportType() {
        return ConversationType.GROUP;
    }

    /**
     * 解析接收者ID列表
     *
     * @param messagePushContent 消息推送上下文对象
     * @return 接收者ID列表
     */
    @Override
    protected List<Long> resolveReceiverIds(MessagePushContent messagePushContent) {
        //目标ID是群ID，从群表中查询群成员ID
        Long conversationId = messagePushContent.getMessageVo().getConversationId();
        return imUserConversationMapper.selectList(
                        new LambdaQueryWrapper<ImUserConversation>()
                                .eq(ImUserConversation::getConversationId, conversationId)
                ).stream()
                .map(ImUserConversation::getUserId)
                .toList();
    }
}
