package cn.okcl.im.socket;

import cn.okcl.im.socket.handler.WsMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * WebSocket消息分发器
 * 负责将消息分发给对应的处理器
 */
@Component
@Slf4j
public class WsMessageDispatcher {
    // 消息类型到处理器的映射 使用enumMap 优化性能
    private final Map<SocketMessageType, WsMessageHandler> handlerMap = new EnumMap<>(SocketMessageType.class);

    /**
     * 构造函数
     * 注入消息处理器列表
     *
     * @param handlers 处理器列表
     */
    public WsMessageDispatcher(List<WsMessageHandler> handlers) {
        for (WsMessageHandler handler : handlers) {
            this.handlerMap.put(handler.getType(), handler);
        }
    }

    /**
     * 分发消息
     *
     * @param userId  用户ID
     * @param message 消息内容
     */
    public void dispatch(Long userId, ResponseMessage<?> message) {
        if (message == null || message.getType() == null) {
            log.warn("收到无效消息（缺少type），userId: {}", userId);
            ResponseMessage<String> errorResponse = new ResponseMessage<>();
            errorResponse.setType(SocketMessageType.ERROR);
            errorResponse.setMessage("消息类型(type)不能为空");
            SessionManager.sendMessage(userId, errorResponse);
            return;
        }

        WsMessageHandler wsMessageHandler = handlerMap.get(message.getType());
        if (wsMessageHandler == null) {
            log.warn("未找到对应的处理器，userId: {}, type: {}", userId, message.getType());
            ResponseMessage<String> responseMessage = new ResponseMessage<>();
            responseMessage.setType(SocketMessageType.ERROR);
            responseMessage.setMessage("不支持的消息类型: " + message.getType());
            SessionManager.sendMessage(userId, responseMessage);
            return;
        }

        // 将完整的消息对象传给具体处理器，内部通过 message.getData() 取业务负载
        wsMessageHandler.handleMessage(message, userId);
    }
}
