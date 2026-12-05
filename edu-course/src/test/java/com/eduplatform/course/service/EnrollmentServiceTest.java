package com.eduplatform.course.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.entity.CourseEnrollment;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseEnrollmentMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseOrderMapper;
import com.eduplatform.course.mapper.LearningProgressMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private CourseEnrollmentMapper enrollmentMapper;

    @Mock
    private LearningProgressMapper progressMapper;

    @Mock
    private CourseOrderMapper orderMapper;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enrollCreatesEnrollmentAndIncrementsStudentCount() {
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(enrollmentMapper.selectOne(any())).thenReturn(null);

        enrollmentService.enroll(1L, 10L);

        ArgumentCaptor<CourseEnrollment> captor = ArgumentCaptor.forClass(CourseEnrollment.class);
        verify(enrollmentMapper).insert(captor.capture());
        CourseEnrollment saved = captor.getValue();
        assertEquals(10L, saved.getUserId());
        assertEquals(1L, saved.getCourseId());
        assertEquals(1, saved.getStatus());
        verify(courseMapper).update(isNull(), any());
    }

    @Test
    void enrollTwiceThrowsBusinessException() {
        CourseEnrollment existing = new CourseEnrollment();
        existing.setStatus(1);
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(enrollmentMapper.selectOne(any())).thenReturn(existing);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> enrollmentService.enroll(1L, 10L));

        assertEquals(ResultCode.ALREADY_ENROLLED.getCode(), exception.getCode());
        verify(enrollmentMapper, never()).insert(any(CourseEnrollment.class));
    }

    @Test
    void cancelWithoutEnrollmentThrowsBusinessException() {
        when(enrollmentMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> enrollmentService.cancel(1L, 10L));

        assertEquals(ResultCode.NOT_ENROLLED.getCode(), exception.getCode());
    }

    @Test
    void cancelMarksEnrollmentCancelledAndDecrementsStudentCount() {
        CourseEnrollment existing = new CourseEnrollment();
        existing.setId(5L);
        existing.setStatus(1);
        when(enrollmentMapper.selectOne(any())).thenReturn(existing);

        enrollmentService.cancel(1L, 10L);

        assertEquals(0, existing.getStatus());
        verify(enrollmentMapper).updateById(existing);
        verify(courseMapper).update(isNull(), any());
    }

    @Test
    void paidCourseWithoutPaidOrderIsRejected() {
        when(courseMapper.selectById(1L)).thenReturn(paidCourse());
        when(enrollmentMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.selectCount(any())).thenReturn(0L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> enrollmentService.enroll(1L, 10L));

        assertEquals(ResultCode.PAYMENT_REQUIRED.getCode(), exception.getCode());
        verify(enrollmentMapper, never()).insert(any(CourseEnrollment.class));
    }

    @Test
    void paidCourseWithPaidOrderEnrolls() {
        when(courseMapper.selectById(1L)).thenReturn(paidCourse());
        when(enrollmentMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.selectCount(any())).thenReturn(1L);

        enrollmentService.enroll(1L, 10L);

        verify(enrollmentMapper).insert(any(CourseEnrollment.class));
    }

    private CourseInfo paidCourse() {
        CourseInfo course = publishedCourse();
        course.setPrice(new BigDecimal("199.00"));
        return course;
    }

    private CourseInfo publishedCourse() {
        CourseInfo course = new CourseInfo();
        course.setId(1L);
        course.setStatus(1);
        return course;
    }
}