package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.CourseStatVO;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.system.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端课程审核
 */
@Service
@RequiredArgsConstructor
public class CourseAuditService {

    private static final int STATUS_PENDING = 3;
    private static final int STATUS_PUBLISHED = 1;
    private static final int STATUS_REJECTED = 4;

    private final CourseInfoMapper courseMapper;
    private final DashboardService dashboardService;
    private final NotificationService notificationService;

    public Page<CourseStatVO> list(int page, int size, Integer status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<CourseInfo> result = courseMapper.selectPage(new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<CourseInfo>()
                        .eq(status != null, CourseInfo::getStatus, status)
                        .orderByAsc(CourseInfo::getSubmitTime)
                        .orderByDesc(CourseInfo::getUpdateTime));
        List<CourseStatVO> records = dashboardService.withTeacherNames(result.getRecords());
        Page<CourseStatVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    @Transactional
    public void approve(Long courseId) {
        CourseInfo course = requireCourse(courseId);
        requirePending(course);
        courseMapper.update(null, new UpdateWrapper<CourseInfo>()
                .eq("id", courseId)
                .set("status", STATUS_PUBLISHED)
                .set("review_time", LocalDateTime.now())
                .set("review_note", null));
        notificationService.notify(course.getTeacherId(), "COURSE_AUDIT",
                "课程审核通过",
                "《" + course.getName() + "》已通过审核并上架，学员现在可以看到这门课程了。",
                "/teacher/courses");
    }

    @Transactional
    public void reject(Long courseId, String note) {
        CourseInfo course = requireCourse(courseId);
        requirePending(course);
        courseMapper.update(null, new UpdateWrapper<CourseInfo>()
                .eq("id", courseId)
                .set("status", STATUS_REJECTED)
                .set("review_time", LocalDateTime.now())
                .set("review_note", note));
        notificationService.notify(course.getTeacherId(), "COURSE_AUDIT",
                "课程未通过审核",
                "《" + course.getName() + "》未通过审核，原因：" + note + "。修改后可重新提交。",
                "/teacher/courses");
    }

    private CourseInfo requireCourse(Long courseId) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        return course;
    }

    private void requirePending(CourseInfo course) {
        if (!Integer.valueOf(STATUS_PENDING).equals(course.getStatus())) {
            throw new BusinessException(ResultCode.COURSE_STATUS_INVALID);
        }
    }
}