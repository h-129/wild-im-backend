package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 联系人状态枚举
 */
@Getter
@AllArgsConstructor
public enum ContactStatus {
    DEFAULT("DEFAULT", "正常"),
    BLACK("BLACK", "已拉黑");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
