package cn.okcl.im.socket;

import cn.okcl.im.utils.SpringContextUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * WebSocket 服务器端点
 */
@ServerEndpoint("/ws/{appId}")
@Slf4j
@Component
public class WebSocket {
    //预留appId参数 用于区分多个端口
    private String appId;
    //socket连接id
    private String socketId;

    /**
     * 连接成功
     *
     * @param session 连接会话
     * @param appId   应用ID参数
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("appId") String appId) throws IOException {
        //校验用户身份
        //获取url中传递的参数
        Map<String, List<String>> paramsMap = session.getRequestParameterMap();
        List<String> params = paramsMap.get("ticket");
        if (CollectionUtils.isEmpty(params)) {
            CloseReason closeReason = new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "ticket参数不存在");
            session.close(closeReason);
            return;
        }
        //解析参数
        String ticket = params.get(0);
        //校验票据
        WsTicketManager wsTicketManager = SpringContextUtil.getBean(WsTicketManager.class);
        Long loginUserId = wsTicketManager.consumeTicket(ticket);
        if (loginUserId == null) {
            CloseReason closeReason = new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "ticket校验失败");
            session.getBasicRemote().sendText(closeReason.getReasonPhrase());
            session.close(closeReason);
            return;
        }
        //设置socket连接id为用户id字符串
        this.socketId = loginUserId.toString();
        this.appId = appId;
        //校验是否存在多个相同的连接
        if (SessionManager.getSession(this.socketId) != null) {
            CloseReason reason = new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "请勿重复连接");
            session.close(reason);
            return;
        }
        //连接成功缓存session
        SessionManager.putSession(this.socketId, session);
        log.debug("服务器连接成功,socketId:{}", this.socketId);
        //发送成功消息
        ResponseMessage<String> response = new ResponseMessage<>();
        response.setType(SocketMessageType.CONNECT_SUCCESS);
        response.setData(this.socketId);
        response.setMessage("服务器连接成功");
        SessionManager.sendMessage(this.socketId, response);
    }

    /**
     * 连接关闭
     *
     * @param session     连接会话
     * @param closeReason 关闭原因
     */
    @OnClose
    public void onClose(Session session, CloseReason closeReason) throws IOException {
        log.debug("服务器连接关闭,socketId:{}", this.socketId);
        if (this.socketId != null) {
            //移除session
            SessionManager.remove(this.socketId, session);
        }

    }

    /**
     * 收到消息处理
     *
     * @param message 消息内容
     * @param session 连接会话
     */
    @OnMessage
    public void onMessage(String message, Session session) throws IOException {
        log.debug("服务器收到消息, socketId:{}, message:{}", this.socketId, message);
        if (StringUtils.isEmpty(message)) {
            return;
        }
        try {
            ObjectMapper objectMapper = SpringContextUtil.getBean(ObjectMapper.class);
            ResponseMessage<?> requestMessage = objectMapper.readValue(message, ResponseMessage.class);
            // 获取消息类型并分发
            WsMessageDispatcher dispatcher = SpringContextUtil.getBean(WsMessageDispatcher.class);
            dispatcher.dispatch(Long.valueOf(this.socketId), requestMessage);

        } catch (InvalidFormatException e) {
            // 专门拦截枚举字段（type）值不合法的情况
            log.warn("ws收到无效的字段值, socketId:{}, value:{}", this.socketId, e.getValue());
            ResponseMessage<String> errorResponse = new ResponseMessage<>();
            errorResponse.setType(SocketMessageType.ERROR);
            if (e.getTargetType() == SocketMessageType.class) {
                errorResponse.setMessage("不支持的消息类型: " + e.getValue());
            } else {
                errorResponse.setMessage("消息字段格式错误: " + e.getValue());
            }
            SessionManager.sendMessage(this.socketId, errorResponse);
        } catch (JsonProcessingException e) {
            // 真正的 JSON 语法错误（比如少了大括号、引号不匹配等）
            log.warn("ws收到非法JSON格式消息, socketId:{}, raw:{}", this.socketId, message);
            ResponseMessage<String> errorResponse = new ResponseMessage<>();
            errorResponse.setType(SocketMessageType.ERROR);
            errorResponse.setMessage("消息格式错误，请发送合法的JSON字符串");
            SessionManager.sendMessage(this.socketId, errorResponse);
        } catch (Exception e) {
            log.error("ws处理消息异常, socketId:{}", this.socketId, e);
        }
    }


    /**
     * 错误处理
     *
     * @param session   连接会话
     * @param throwable 错误信息
     */
    @OnError
    public void onError(Session session, Throwable throwable) throws IOException {
        log.error("ws错误,appId:{}", appId, throwable);
        if (session.isOpen()) {
            session.getBasicRemote().sendText("ws错误:" + throwable.getMessage());
            session.close();
        }
    }
}
