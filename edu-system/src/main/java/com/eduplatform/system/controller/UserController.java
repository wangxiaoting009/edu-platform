package com.eduplatform.system.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.system.dto.ChangePasswordRequest;
import com.eduplatform.system.dto.UpdateProfileRequest;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.security.LoginUser;
import com.eduplatform.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public R<SysUser> getProfile() {
        return R.ok(userService.getCurrentUser());
    }

    @PutMapping("/profile")
    public R<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        userService.updateProfile(request);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<SysUser> getUser(@PathVariable Long id,
                              @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(userService.getUserById(id, loginUser.getUserId(), isAdmin(loginUser)));
    }

    @PutMapping("/password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        userService.changePassword(request, loginUser.getUserId());
        return R.ok();
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser != null && "ADMIN".equals(loginUser.getRole());
    }
}
