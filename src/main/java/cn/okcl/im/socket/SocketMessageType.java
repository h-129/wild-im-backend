package cn.okcl.im.socket;

import lombok.Getter;

/**
 * socket消息类型
 */
@Getter
public enum SocketMessageType {
    CONNECT_SUCCESS("CONNECT_SUCCESS", "连接成功"),
    PING("PING", "心跳"),
    PONG("PONG", "心跳响应"),
    TYPING("TYPING", "正在输入"),
    MESSAGE("MESSAGE", "消息"),
    CALL("CALL", "语音 | 视频通话"),
    CALL_REPLY("CALL_REPLY", "呼叫回复"),
    OFFER("OFFER", "呼叫"),
    ANSWER("ANSWER", "回答"),
    CANDIDATE("CANDIDATE", "候选地址"),
    HANGUP("HANGUP", "挂断"),
    ERROR("ERROR", "错误");

    private final String type;
    private final String message;

    /**
     * 构造函数
     *
     * @param type    消息类型
     * @param message 消息描述信息
     */
    SocketMessageType(String type, String message) {
        this.type = type;
        this.message = message;
    }
}
