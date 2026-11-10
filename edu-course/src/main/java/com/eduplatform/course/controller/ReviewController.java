package com.eduplatform.course.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.ReviewListVO;
import com.eduplatform.course.dto.ReviewRequest;
import com.eduplatform.course.service.ReviewService;
import com.eduplatform.system.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/course/{courseId}")
    public R<ReviewListVO> list(@PathVariable Long courseId,
                                @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(reviewService.list(courseId, loginUser.getUserId()));
    }

    @PostMapping("/course/{courseId}")
    public R<Void> submit(@PathVariable Long courseId,
                          @Valid @RequestBody ReviewRequest request,
                          @AuthenticationPrincipal LoginUser loginUser) {
        reviewService.submit(courseId, request, loginUser.getUserId());
        return R.ok();
    }

    @DeleteMapping("/course/{courseId}")
    public R<Void> delete(@PathVariable Long courseId,
                          @AuthenticationPrincipal LoginUser loginUser) {
        reviewService.delete(courseId, loginUser.getUserId());
        return R.ok();
    }
}