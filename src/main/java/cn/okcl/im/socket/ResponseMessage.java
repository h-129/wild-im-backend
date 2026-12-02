package cn.okcl.im.socket;

import lombok.Data;

/**
 * 响应消息
 *
 * @param <T> 响应数据类型
 */
@Data
public class ResponseMessage<T> {
    private SocketMessageType type;
    private T data;
    private String message;
}
