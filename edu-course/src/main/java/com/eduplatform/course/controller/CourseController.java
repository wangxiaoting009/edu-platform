package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.CourseCreateRequest;
import com.eduplatform.course.dto.CourseDetailVO;
import com.eduplatform.course.entity.CourseCategory;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.service.CourseService;
import com.eduplatform.system.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/list")
    public R<Page<CourseInfo>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) String priceType,
            @RequestParam(required = false) Integer difficulty) {
        return R.ok(courseService.listCourses(page, size, categoryId, keyword, sort, priceType, difficulty));
    }

    @GetMapping("/{id}")
    public R<CourseDetailVO> detail(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(courseService.getCourseDetail(id,
                loginUser != null ? loginUser.getUserId() : null,
                isAdmin(loginUser)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Long> create(@Valid @RequestBody CourseCreateRequest request,
                          @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(courseService.createCourse(request, loginUser.getUserId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Void> update(@PathVariable Long id,
                          @Valid @RequestBody CourseCreateRequest request,
                          @AuthenticationPrincipal LoginUser loginUser) {
        courseService.updateCourse(id, request, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Void> publish(@PathVariable Long id,
                           @AuthenticationPrincipal LoginUser loginUser) {
        if (isAdmin(loginUser)) {
            courseService.publishCourse(id, loginUser.getUserId(), true);
        } else {
            courseService.submitForReview(id, loginUser.getUserId(), false);
        }
        return R.ok();
    }

    @PutMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Void> submit(@PathVariable Long id,
                          @AuthenticationPrincipal LoginUser loginUser) {
        courseService.submitForReview(id, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @PutMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Void> unpublish(@PathVariable Long id,
                             @AuthenticationPrincipal LoginUser loginUser) {
        courseService.unpublishCourse(id, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public R<Void> delete(@PathVariable Long id,
                          @AuthenticationPrincipal LoginUser loginUser) {
        courseService.deleteCourse(id, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @GetMapping("/category/tree")
    public R<List<CourseCategory>> categoryTree() {
        return R.ok(courseService.getCategoryTree());
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser != null && "ADMIN".equals(loginUser.getRole());
    }
}
