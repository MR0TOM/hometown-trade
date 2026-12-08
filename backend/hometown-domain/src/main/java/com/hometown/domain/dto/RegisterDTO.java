package com.hometown.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "注册参数")
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{3,15}$", message = "用户名需以字母开头，4-16 位字母数字下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需为 6-20 位")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称最长 20 个字符")
    private String nickname;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "注册身份：USER 买家 / SELLER 商家", example = "USER")
    private String roleCode;

    @Schema(description = "店铺名称（商家注册时必填）")
    private String shopName;

    @Schema(description = "店铺所在地省份")
    private String province;

    @Schema(description = "店铺所在地城市")
    private String city;

    private String captchaKey;

    private String captchaCode;
}