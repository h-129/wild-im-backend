package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通话类型枚举
 */
@Getter
@AllArgsConstructor
public enum CallType {
    VOICE("VOICE", "语音通话"),
    VIDEO("VIDEO", "视频通话");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;
}
