package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.ChapterRequest;
import com.eduplatform.course.dto.CourseContentVO;
import com.eduplatform.course.dto.LessonRequest;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.service.TeacherCourseService;
import com.eduplatform.system.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师工作台：课程内容管理。
 * 角色限制由 SecurityConfig 的 /api/v1/teacher/** 规则保证。
 */
@RestController
@RequestMapping("/api/v1/teacher")
@RequiredArgsConstructor
public class TeacherCourseController {

    private final TeacherCourseService teacherCourseService;

    @GetMapping("/course/list")
    public R<Page<CourseInfo>> listCourses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(teacherCourseService.listCourses(page, size, status,
                loginUser.getUserId(), isAdmin(loginUser)));
    }

    @GetMapping("/course/{id}")
    public R<CourseInfo> getCourse(@PathVariable Long id,
                                   @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(teacherCourseService.getCourseForEdit(id, loginUser.getUserId(), isAdmin(loginUser)));
    }

    @GetMapping("/course/{id}/content")
    public R<CourseContentVO> getContent(@PathVariable Long id,
                                         @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(teacherCourseService.getContent(id, loginUser.getUserId(), isAdmin(loginUser)));
    }

    @PostMapping("/course/{courseId}/chapter")
    public R<Long> createChapter(@PathVariable Long courseId,
                                 @Valid @RequestBody ChapterRequest request,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(teacherCourseService.createChapter(courseId, request,
                loginUser.getUserId(), isAdmin(loginUser)));
    }

    @PutMapping("/chapter/{id}")
    public R<Void> updateChapter(@PathVariable Long id,
                                 @Valid @RequestBody ChapterRequest request,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        teacherCourseService.updateChapter(id, request, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @DeleteMapping("/chapter/{id}")
    public R<Void> deleteChapter(@PathVariable Long id,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        teacherCourseService.deleteChapter(id, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @PostMapping("/chapter/{chapterId}/lesson")
    public R<Long> createLesson(@PathVariable Long chapterId,
                                @Valid @RequestBody LessonRequest request,
                                @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(teacherCourseService.createLesson(chapterId, request,
                loginUser.getUserId(), isAdmin(loginUser)));
    }

    @PutMapping("/lesson/{id}")
    public R<Void> updateLesson(@PathVariable Long id,
                                @Valid @RequestBody LessonRequest request,
                                @AuthenticationPrincipal LoginUser loginUser) {
        teacherCourseService.updateLesson(id, request, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    @DeleteMapping("/lesson/{id}")
    public R<Void> deleteLesson(@PathVariable Long id,
                                @AuthenticationPrincipal LoginUser loginUser) {
        teacherCourseService.deleteLesson(id, loginUser.getUserId(), isAdmin(loginUser));
        return R.ok();
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser != null && "ADMIN".equals(loginUser.getRole());
    }
}