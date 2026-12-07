package cn.okcl.im.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 群角色枚举
 */
@Getter
@AllArgsConstructor
public enum GroupMemberRole {
    OWNER("OWNER", "群主"),
    ADMIN("ADMIN", "管理员"),
    MEMBER("MEMBER", "普通成员");

    @EnumValue  // MyBatis-Plus 读写数据库时自动映射这个字段
    @JsonValue  // 返回给前端 JSON 时直接序列化成 "OWNER" 这种字符串
    private final String code;
    private final String desc;
}
