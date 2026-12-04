package cn.okcl.im.strategy.message;

import cn.okcl.im.enums.MessageType;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 消息处理工厂工厂类
 */
@Component
public class MessageHandlerFactory {
    // 消息类型到消息内容处理类的映射
    private final Map<MessageType, MessageContentHandler> handlerMap;

    /**
     * 构造函数
     *
     * @param messageContentHandlers 消息内容处理类列表
     */
    public MessageHandlerFactory(List<MessageContentHandler> messageContentHandlers) {
        this.handlerMap = messageContentHandlers.stream()
                .collect(Collectors.toMap(MessageContentHandler::getSupportType, Function.identity()));
    }

    /**
     * 根据消息类型获取消息内容处理类
     *
     * @param messageType 消息类型
     * @return 消息内容处理类
     * @throws BusinessException 如果没有找到对应的消息处理类
     */
    public MessageContentHandler getHandler(MessageType messageType) {
        MessageContentHandler messageContentHandler = handlerMap.get(messageType);
        if (messageContentHandler == null) {
            throw new BusinessException(ResultCodeEnum.FAILED, "不支持的消息类型：" + messageType);
        }
        return messageContentHandler;
    }
}
