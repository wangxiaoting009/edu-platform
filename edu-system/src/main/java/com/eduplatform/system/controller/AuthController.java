package com.eduplatform.system.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.system.dto.LoginRequest;
import com.eduplatform.system.dto.LoginResponse;
import com.eduplatform.system.dto.RegisterRequest;
import com.eduplatform.system.security.LoginUser;
import com.eduplatform.system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return R.ok(authService.login(request));
    }

    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return R.ok();
    }

    @PostMapping("/logout")
    public R<Void> logout(@AuthenticationPrincipal LoginUser loginUser) {
        authService.logout(loginUser != null ? loginUser.getUserId() : null);
        return R.ok("退出成功", null);
    }
}
