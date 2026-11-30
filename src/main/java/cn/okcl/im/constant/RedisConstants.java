package cn.okcl.im.constant;

/**
 * redis常量类
 */
public class RedisConstants {
    /**
     * WebSocket 一次性认证票据 Key 前缀
     */
    public static final String WS_TICKET_KEY_PREFIX = "im:ws:ticket:";

    /**
     * WebSocket 票据过期时间（秒）
     */
    public static final long WS_TICKET_EXPIRE_SECONDS = 30L;
}
