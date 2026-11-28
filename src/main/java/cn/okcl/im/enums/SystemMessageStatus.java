package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统消息状态枚举
 */
@Getter
@AllArgsConstructor
public enum SystemMessageStatus {
    PENDING("PENDING", "待处理"),
    ACCEPTED("ACCEPTED", "已同意"),
    REJECTED("REJECTED", "已拒绝");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
