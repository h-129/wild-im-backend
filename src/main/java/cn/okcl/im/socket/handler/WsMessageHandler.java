package cn.okcl.im.socket.handler;

import cn.okcl.im.socket.ResponseMessage;
import cn.okcl.im.socket.SocketMessageType;

/**
 * WebSocket消息处理接口
 */
public interface WsMessageHandler {
    /**
     * 获取消息类型
     *
     * @return 消息类型
     */
    SocketMessageType getType();

    /**
     * 处理消息
     *
     * @param message 消息内容
     * @param userId  消息发送者ID
     */
    void handleMessage(ResponseMessage<?> message, Long userId);
}
