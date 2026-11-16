package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.AuditRequest;
import com.eduplatform.course.dto.CourseStatVO;
import com.eduplatform.course.service.CourseAuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端课程审核
 */
@RestController
@RequestMapping("/api/v1/admin/course")
@RequiredArgsConstructor
public class AdminCourseController {

    private final CourseAuditService courseAuditService;

    @GetMapping("/list")
    public R<Page<CourseStatVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return R.ok(courseAuditService.list(page, size, status));
    }

    @PutMapping("/{id}/approve")
    public R<Void> approve(@PathVariable Long id) {
        courseAuditService.approve(id);
        return R.ok();
    }

    @PutMapping("/{id}/reject")
    public R<Void> reject(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        courseAuditService.reject(id, request.getNote());
        return R.ok();
    }
}