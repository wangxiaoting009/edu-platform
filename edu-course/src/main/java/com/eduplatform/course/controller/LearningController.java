package com.eduplatform.course.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.LearningCourseVO;
import com.eduplatform.course.dto.ProgressReportRequest;
import com.eduplatform.course.service.LearningService;
import com.eduplatform.system.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/learning")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping("/{courseId}")
    public R<LearningCourseVO> learningCourse(@PathVariable Long courseId,
                                              @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(learningService.getLearningCourse(courseId, loginUser.getUserId(), isAdmin(loginUser)));
    }

    @PutMapping("/progress")
    public R<Integer> reportProgress(@Valid @RequestBody ProgressReportRequest request,
                                     @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(learningService.reportProgress(request, loginUser.getUserId()));
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser != null && "ADMIN".equals(loginUser.getRole());
    }
}