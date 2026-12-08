package com.hometown.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录成功返回：token + 用户信息")
public class LoginVO {

    private String token;

    private long expireSeconds;

    private UserVO user;
}