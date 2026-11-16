package com.eduplatform.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.system.dto.NotificationVO;
import com.eduplatform.system.security.LoginUser;
import com.eduplatform.system.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站内通知
 */
@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/list")
    public R<Page<NotificationVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(notificationService.list(loginUser.getUserId(), page, size));
    }

    @GetMapping("/unread-count")
    public R<Long> unreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(notificationService.unreadCount(loginUser.getUserId()));
    }

    @PutMapping("/{id}/read")
    public R<Void> markRead(@PathVariable Long id,
                            @AuthenticationPrincipal LoginUser loginUser) {
        notificationService.markRead(id, loginUser.getUserId());
        return R.ok();
    }

    @PutMapping("/read-all")
    public R<Void> markAllRead(@AuthenticationPrincipal LoginUser loginUser) {
        notificationService.markAllRead(loginUser.getUserId());
        return R.ok();
    }
}