package cn.okcl.im.strategy.message.impl;

import cn.okcl.im.enums.MessageType;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.strategy.message.AbstractMessageHandler;
import org.springframework.stereotype.Component;

/**
 * 文本消息处理类
 *
 */
@Component
public class TextMessageHandler extends AbstractMessageHandler {
    /**
     * 交由具体消息子类实现各自必填项校验
     *
     * @param sendMessageDto 发送消息DTO
     */
    @Override
    protected void validate(SendMessageDto sendMessageDto) {
        String content = sendMessageDto.getContent();
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("文本消息内容不能为空");
        }
    }

    /**
     * 获取支持的消息类型
     *
     * @return 支持的消息类型
     */
    @Override
    public MessageType getSupportType() {
        return MessageType.TEXT;
    }
}
