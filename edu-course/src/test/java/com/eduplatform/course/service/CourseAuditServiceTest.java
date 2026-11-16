package com.eduplatform.course.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.system.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseAuditServiceTest {

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private DashboardService dashboardService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CourseAuditService courseAuditService;

    @Test
    void approvePendingCoursePublishesAndNotifiesTeacher() {
        when(courseMapper.selectById(1L)).thenReturn(course(3, "Go 微服务实战"));

        courseAuditService.approve(1L);

        verify(courseMapper).update(isNull(), any());
        verify(notificationService).notify(eq(2L), eq("COURSE_AUDIT"), eq("课程审核通过"),
                contains("Go 微服务实战"), eq("/teacher/courses"));
    }

    @Test
    void rejectPendingCourseStoresReasonAndNotifiesTeacher() {
        when(courseMapper.selectById(1L)).thenReturn(course(3, "Go 微服务实战"));

        courseAuditService.reject(1L, "课程介绍不完整");

        verify(courseMapper).update(isNull(), any());
        verify(notificationService).notify(eq(2L), eq("COURSE_AUDIT"), eq("课程未通过审核"),
                contains("课程介绍不完整"), eq("/teacher/courses"));
    }

    @Test
    void approveNonPendingCourseThrowsBusinessException() {
        when(courseMapper.selectById(1L)).thenReturn(course(1, "已发布课程"));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> courseAuditService.approve(1L));

        assertEquals(ResultCode.COURSE_STATUS_INVALID.getCode(), exception.getCode());
        verify(courseMapper, never()).update(any(), any());
        verify(notificationService, never()).notify(any(), any(), any(), any(), any());
    }

    private CourseInfo course(int status, String name) {
        CourseInfo course = new CourseInfo();
        course.setId(1L);
        course.setTeacherId(2L);
        course.setStatus(status);
        course.setName(name);
        return course;
    }
}