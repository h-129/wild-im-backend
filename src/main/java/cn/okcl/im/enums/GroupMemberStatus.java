package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 群成员状态枚举
 */
@Getter
@AllArgsConstructor
public enum GroupMemberStatus {
    NORMAL("NORMAL", "正常"),
    MUTED("MUTED", "单人禁言");
    @EnumValue
    @JsonValue
    private final String type;
    private final String message;
}

