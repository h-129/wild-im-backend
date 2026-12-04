package cn.okcl.im.socket.handler;

import cn.okcl.im.socket.ResponseMessage;
import cn.okcl.im.socket.SessionManager;
import cn.okcl.im.socket.SocketMessageType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Ping消息处理类
 */
@Component
@Slf4j
public class PingMessageHandler implements WsMessageHandler {

    /**
     * 获取消息类型
     *
     * @return 消息类型
     */
    @Override
    public SocketMessageType getType() {
        return SocketMessageType.PING;
    }

    /**
     * 处理消息
     *
     * @param message 消息内容
     * @param userId  消息发送者ID
     */
    @Override
    public void handleMessage(ResponseMessage<?> message, Long userId) {
        log.debug("收到心跳消息, userId: {}", userId);
        ResponseMessage<?> responseMessage = new ResponseMessage<>();
        responseMessage.setType(SocketMessageType.PONG);
        responseMessage.setMessage("success");
        SessionManager.sendMessage(userId, responseMessage);
        log.debug("发送心跳消息, userId: {}", userId);
    }
}
