package cn.okcl.im.model.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 用户编辑DTO
 */
@Data
public class UserEditDto {
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long id;
    /**
     * 昵称
     */
    @NotBlank(message = "昵称不能为空")
    @Size(max = 10, message = "昵称最多10个字符")
    private String nickname;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 个性签名
     */
    @Size(max = 20, message = "个性签名最多20个字符")
    private String motto;
    /**
     * 性别 (0:未知, 1:男, 2:女)
     */
    @NotNull(message = "性别不能为空")
    @Min(value = 0, message = "性别参数不合法")
    @Max(value = 2, message = "性别参数不合法")
    private Integer sex;
}
