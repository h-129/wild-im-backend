package cn.okcl.im.strategy.message;

import cn.okcl.im.enums.MessageType;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.model.entity.ImMessage;

/**
 * 消息内容处理接口
 */
public interface MessageContentHandler {
    /**
     * 获取支持的消息类型
     *
     * @return 支持的消息类型
     */
    MessageType getSupportType();

    /**
     * 构建并验证消息内容
     *
     * @param sendMessageDto 发送消息DTO
     * @return 构建后的消息实体
     */
    ImMessage buildAndValidate(SendMessageDto sendMessageDto);
}
