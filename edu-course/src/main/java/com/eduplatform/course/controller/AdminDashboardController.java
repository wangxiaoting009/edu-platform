package com.eduplatform.course.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.AdminDashboardVO;
import com.eduplatform.course.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端数据看板
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public R<AdminDashboardVO> dashboard() {
        return R.ok(dashboardService.adminDashboard());
    }
}