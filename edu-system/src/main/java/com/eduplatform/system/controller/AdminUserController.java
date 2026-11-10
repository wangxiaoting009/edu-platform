package com.eduplatform.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.system.dto.AdminUserVO;
import com.eduplatform.system.dto.ResetPasswordRequest;
import com.eduplatform.system.dto.UserRoleUpdateRequest;
import com.eduplatform.system.dto.UserStatusUpdateRequest;
import com.eduplatform.system.security.LoginUser;
import com.eduplatform.system.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端：用户管理。访问权限由 SecurityConfig 的 /api/v1/admin/** 规则保证。
 */
@RestController
@RequestMapping("/api/v1/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/list")
    public R<Page<AdminUserVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        return R.ok(adminUserService.list(page, size, keyword, role, status));
    }

    @PutMapping("/{id}/role")
    public R<Void> updateRole(@PathVariable Long id,
                              @Valid @RequestBody UserRoleUpdateRequest request,
                              @AuthenticationPrincipal LoginUser loginUser) {
        adminUserService.updateRole(id, request.getRole(), loginUser.getUserId());
        return R.ok();
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Valid @RequestBody UserStatusUpdateRequest request,
                                @AuthenticationPrincipal LoginUser loginUser) {
        adminUserService.updateStatus(id, request.getStatus(), loginUser.getUserId());
        return R.ok();
    }

    @PutMapping("/{id}/password")
    public R<Void> resetPassword(@PathVariable Long id,
                                 @Valid @RequestBody ResetPasswordRequest request) {
        adminUserService.resetPassword(id, request.getPassword());
        return R.ok();
    }
}