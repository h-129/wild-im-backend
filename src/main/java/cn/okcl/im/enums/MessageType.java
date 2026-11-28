package cn.okcl.im.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum MessageType {
    TEXT("TEXT", "文本"),
    IMAGE("IMAGE", "图片"),
    VOICE("VOICE", "语音"),
    FILE("FILE", "文件"),
    VIDEO_CALL("VIDEO_CALL", "视频通话"),
    VOICE_CALL("VOICE_CALL", "语音通话"),
    WITHDRAW("WITHDRAW", "撤回"),
    INIT_GROUP("INIT_GROUP", "群组创建时初始化消息"),
    ADD_GROUP_USER("ADD_GROUP_USER", "添加群成员"),
    REMOVE_GROUP_USER("REMOVE_GROUP_USER", "移除群成员"),
    RENAME_GROUP("RENAME_GROUP", "重命名群组"),
    EXIT_GROUP("EXIT_GROUP", "退出群组"),
    DISBAND_GROUP("DISBAND_GROUP", "解散群组"),
    CUSTOM("CUSTOM", "自定义消息");
    private final String type;
    private final String message;
}
