package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.EnrollmentVO;
import com.eduplatform.course.service.EnrollmentService;
import com.eduplatform.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollment")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/{courseId}")
    public R<Void> enroll(@PathVariable Long courseId,
                          @AuthenticationPrincipal LoginUser loginUser) {
        enrollmentService.enroll(courseId, loginUser.getUserId());
        return R.ok();
    }

    @DeleteMapping("/{courseId}")
    public R<Void> cancel(@PathVariable Long courseId,
                          @AuthenticationPrincipal LoginUser loginUser) {
        enrollmentService.cancel(courseId, loginUser.getUserId());
        return R.ok();
    }

    @GetMapping("/my")
    public R<Page<EnrollmentVO>> myCourses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size,
            @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(enrollmentService.listMy(page, size, loginUser.getUserId()));
    }
}