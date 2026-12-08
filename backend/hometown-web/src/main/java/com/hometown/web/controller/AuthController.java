package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.LoginDTO;
import com.hometown.domain.dto.RegisterDTO;
import com.hometown.domain.vo.CaptchaVO;
import com.hometown.domain.vo.LoginVO;
import com.hometown.domain.vo.UserVO;
import com.hometown.service.auth.AuthService;
import com.hometown.service.captcha.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证", description = "注册、登录、验证码")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public R<CaptchaVO> captcha() {
        return R.ok(captchaService.generate());
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok("登录成功", authService.login(dto));
    }

    @Operation(summary = "注册（买家/商家）")
    @PostMapping("/register")
    public R<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return R.ok("注册成功", authService.register(dto));
    }

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public R<UserVO> me() {
        return R.ok(authService.currentUser(UserContext.userId()));
    }

    @Operation(summary = "退出登录（前端清除 token 即可）")
    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok("已退出登录", null);
    }
}
