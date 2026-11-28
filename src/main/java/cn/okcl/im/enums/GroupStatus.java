package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 群状态枚举
 */
@Getter
@AllArgsConstructor
public enum GroupStatus {
    DEFAULT("DEFAULT", "正常"),
    MUTED("MUTED", "全员禁言"),
    DISBANDED("DISBANDED", "已解散"),
    BANNED("BANNED", "已封禁");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
