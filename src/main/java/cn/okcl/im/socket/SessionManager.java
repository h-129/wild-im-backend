package cn.okcl.im.socket;

import cn.okcl.im.utils.SpringContextUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.Session;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.ConcurrentHashMap;

/**
 * ws连接会话管理类
 * 用于管理ws连接会话，包括连接、关闭、发送消息等操作
 */
@Slf4j
public class SessionManager {
    // 会话池
    private static final ConcurrentHashMap<String, Session> SESSION_POOL = new ConcurrentHashMap<>();

    /**
     * 发送文本消息
     *
     * @param socketId socket连接id
     * @param message  消息
     */
    public static void sendMessage(String socketId, String message) {
        if (StringUtils.isEmpty(socketId) || message == null) {
            return;
        }
        Session session = SESSION_POOL.get(socketId);
        if (session == null || !session.isOpen()) {
            return;
        }
        session.getAsyncRemote().sendText(message, result -> {
            if (!result.isOK()) {
                log.error("ws发送消息失败, socketId:{}", socketId, result.getException());
            }
        });
    }

    /**
     * 发送消息
     *
     * @param socketId socket连接id
     * @param data     消息数据
     */
    public static void sendMessage(String socketId, ResponseMessage<?> data) {
        if (data == null) {
            return;
        }
        try {
            ObjectMapper objectMapper = SpringContextUtil.getBean(ObjectMapper.class);
            sendMessage(socketId, objectMapper.writeValueAsString(data));
        } catch (JsonProcessingException e) {
            log.error("ws消息序列化失败, socketId:{}", socketId, e);
        }
    }

    /**
     * 发送消息
     *
     * @param userId 用户id
     * @param data   消息数据
     */
    public static void sendMessage(Long userId, ResponseMessage<?> data) {
        if (userId == null) {
            return;
        }
        sendMessage(userId.toString(), data);
    }

    /**
     * 放入会话池
     *
     * @param socketId socket连接id
     * @param session  会话对象
     */
    public static void putSession(String socketId, Session session) {
        if (StringUtils.isEmpty(socketId) || session == null) {
            return;
        }
        SESSION_POOL.put(socketId, session);
    }

    /**
     * 获取会话
     *
     * @param socketId socket连接id
     * @return 会话对象
     */
    public static Session getSession(String socketId) {
        return SESSION_POOL.get(socketId);
    }

    /**
     * 从会话池移除会话（校验 session 实例，防止刷新页面时旧连接误删新连接）
     *
     * @param socketId socket连接id
     * @param session  会话对象
     */
    public static void remove(String socketId, Session session) {
        if (StringUtils.isEmpty(socketId) || session == null) {
            return;
        }
        //防止刷新页面时旧连接误删新连接
        SESSION_POOL.remove(socketId, session);
    }

    /**
     * 获取会话池大小
     *
     * @return 会话池大小
     */
    public static int size() {
        return SESSION_POOL.size();
    }

    /**
     * 判断会话是否在线
     *
     * @param socketId socket连接id
     * @return 是否在线
     */
    public static boolean isOnline(String socketId) {
        if (StringUtils.isEmpty(socketId)) {
            return false;
        }
        Session session = SESSION_POOL.get(socketId);
        return session != null && session.isOpen();
    }

    /**
     * 判断用户是否在线
     *
     * @param userId 用户id
     * @return 是否在线
     */
    public static boolean isOnline(Long userId) {
        return userId != null && isOnline(String.valueOf(userId));
    }
}