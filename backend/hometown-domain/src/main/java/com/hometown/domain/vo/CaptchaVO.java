package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "图形验证码")
public class CaptchaVO {

    @Schema(description = "验证码标识，登录时原样回传")
    private String key;

    @Schema(description = "验证码图片（Base64）")
    private String image;

    @Schema(description = "是否启用验证码校验")
    private boolean enabled;

    @Schema(description = "验证码答案，仅开发环境回显，便于接口测试")
    private String code;
}

