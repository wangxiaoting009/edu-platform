package com.eduplatform.course.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.TeacherDashboardVO;
import com.eduplatform.course.service.DashboardService;
import com.eduplatform.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师工作台数据看板
 */
@RestController
@RequestMapping("/api/v1/teacher")
@RequiredArgsConstructor
public class TeacherDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public R<TeacherDashboardVO> dashboard(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(dashboardService.teacherDashboard(loginUser.getUserId()));
    }
}