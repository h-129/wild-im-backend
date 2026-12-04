package cn.okcl.im.socket.handler;

import cn.okcl.im.model.dto.TypingSendPayload;
import cn.okcl.im.model.vo.TypingPushPayload;
import cn.okcl.im.socket.ResponseMessage;
import cn.okcl.im.socket.SessionManager;
import cn.okcl.im.socket.SocketMessageType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 正在输入消息处理类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TypingMessageHandler implements WsMessageHandler {
    private final ObjectMapper objectMapper;

    /**
     * 获取消息类型
     *
     * @return 消息类型
     */
    @Override
    public SocketMessageType getType() {
        return SocketMessageType.TYPING;
    }

    /**
     * 处理消息
     *
     * @param message 消息内容
     * @param userId  消息发送者ID
     */
    @Override
    public void handleMessage(ResponseMessage<?> message, Long userId) {
        log.info("正在输入消息: {}", message);
        if (message.getData() == null) return;
        TypingSendPayload typingSendPayload = objectMapper.convertValue(message.getData(), TypingSendPayload.class);
        if (typingSendPayload.getConversationId() == null || typingSendPayload.getTargetId() == null) {
            return;
        }
        //不给发送者发送
        if (typingSendPayload.getTargetId().equals(userId)) {
            return;
        }
        //封装下行包
        ResponseMessage<TypingPushPayload> responseMessage = new ResponseMessage<>();
        responseMessage.setType(SocketMessageType.TYPING);
        TypingPushPayload typingPushPayload = new TypingPushPayload();
        typingPushPayload.setConversationId(typingSendPayload.getConversationId());
        typingPushPayload.setFromUserId(userId);
        responseMessage.setData(typingPushPayload);
        SessionManager.sendMessage(typingSendPayload.getTargetId(), responseMessage);
    }
}
