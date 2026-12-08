package com.hometown.web.controller;

import com.hometown.common.api.R;
import com.hometown.common.security.UserContext;
import com.hometown.domain.dto.PasswordDTO;
import com.hometown.domain.vo.UserVO;
import com.hometown.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户中心")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "查询个人资料")
    @GetMapping("/profile")
    public R<UserVO> profile() {
        return R.ok(userService.profile(UserContext.userId()));
    }

    @Operation(summary = "修改个人资料")
    @PutMapping("/profile")
    public R<Void> update(@RequestBody UserVO vo) {
        userService.updateProfile(UserContext.userId(), vo);
        return R.ok("资料已更新", null);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public R<Void> password(@Valid @RequestBody PasswordDTO dto) {
        userService.changePassword(UserContext.userId(), dto);
        return R.ok("密码已修改", null);
    }
}
