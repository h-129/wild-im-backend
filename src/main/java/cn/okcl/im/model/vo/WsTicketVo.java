package cn.okcl.im.model.vo;

import lombok.Builder;
import lombok.Data;

/**
 * WebSocket 认证票据Vo
 */
@Data
@Builder
public class WsTicketVo {
    /**
     * 一次性连接票据
     */
    private String ticket;
    /**
     * 过期时间
     */
    private Long expireTime;
}
