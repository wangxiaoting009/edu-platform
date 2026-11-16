package com.eduplatform.course.controller;

import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.InstructorProfileRequest;
import com.eduplatform.course.dto.InstructorVO;
import com.eduplatform.course.service.InstructorService;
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

/**
 * 讲师主页 + 讲师资料
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class InstructorController {

    private final InstructorService instructorService;

    @GetMapping("/instructor/{id}")
    public R<InstructorVO> profile(@PathVariable Long id) {
        return R.ok(instructorService.getProfile(id));
    }

    @GetMapping("/teacher/profile")
    public R<InstructorVO> myProfile(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(instructorService.getProfile(loginUser.getUserId()));
    }

    @PutMapping("/teacher/profile")
    public R<Void> updateProfile(@AuthenticationPrincipal LoginUser loginUser,
                                 @Valid @RequestBody InstructorProfileRequest request) {
        instructorService.updateProfile(loginUser.getUserId(), request);
        return R.ok();
    }
}