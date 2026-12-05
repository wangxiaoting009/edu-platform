package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.EnrollmentVO;
import com.eduplatform.course.entity.CourseEnrollment;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseOrder;
import com.eduplatform.course.entity.LearningProgress;
import com.eduplatform.course.mapper.CourseEnrollmentMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseOrderMapper;
import com.eduplatform.course.mapper.LearningProgressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 选课报名
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_CANCELLED = 0;
    private static final int COURSE_PUBLISHED = 1;

    private final CourseInfoMapper courseMapper;
    private final CourseEnrollmentMapper enrollmentMapper;
    private final LearningProgressMapper progressMapper;
    private final CourseOrderMapper orderMapper;

    /**
     * 报名课程。当前为 MVP：不接入真实支付，付费课程也直接报名。
     */
    @Transactional
    public void enroll(Long courseId, Long userId) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null || !Integer.valueOf(COURSE_PUBLISHED).equals(course.getStatus())) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }

        CourseEnrollment enrollment = getEnrollment(userId, courseId);
        if (enrollment != null && Integer.valueOf(STATUS_ACTIVE).equals(enrollment.getStatus())) {
            throw new BusinessException(ResultCode.ALREADY_ENROLLED);
        }

        BigDecimal price = course.getPrice();
        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
            Long paid = orderMapper.selectCount(new LambdaQueryWrapper<CourseOrder>()
                    .eq(CourseOrder::getUserId, userId)
                    .eq(CourseOrder::getCourseId, courseId)
                    .eq(CourseOrder::getStatus, CourseOrder.STATUS_PAID));
            if (paid == null || paid == 0) {
                throw new BusinessException(ResultCode.PAYMENT_REQUIRED);
            }
        }

        if (enrollment == null) {
            enrollment = new CourseEnrollment();
            enrollment.setUserId(userId);
            enrollment.setCourseId(courseId);
            enrollment.setStatus(STATUS_ACTIVE);
            enrollment.setProgress(0);
            enrollmentMapper.insert(enrollment);
        } else {
            enrollment.setStatus(STATUS_ACTIVE);
            enrollment.setEnrollTime(LocalDateTime.now());
            enrollmentMapper.updateById(enrollment);
        }

        courseMapper.update(null, new LambdaUpdateWrapper<CourseInfo>()
                .setSql("student_count = COALESCE(student_count, 0) + 1")
                .eq(CourseInfo::getId, courseId));
    }

    /**
     * 取消报名，保留学习进度，重新报名后可继续。
     */
    @Transactional
    public void cancel(Long courseId, Long userId) {
        CourseEnrollment enrollment = getEnrollment(userId, courseId);
        if (enrollment == null || !Integer.valueOf(STATUS_ACTIVE).equals(enrollment.getStatus())) {
            throw new BusinessException(ResultCode.NOT_ENROLLED);
        }

        enrollment.setStatus(STATUS_CANCELLED);
        enrollmentMapper.updateById(enrollment);

        courseMapper.update(null, new LambdaUpdateWrapper<CourseInfo>()
                .setSql("student_count = GREATEST(COALESCE(student_count, 0) - 1, 0)")
                .eq(CourseInfo::getId, courseId));
    }

    public boolean isEnrolled(Long userId, Long courseId) {
        if (userId == null) {
            return false;
        }
        return isEnrolled(getEnrollment(userId, courseId));
    }

    /**
     * 复用已查出的报名记录，避免调用方为拿状态再查一次库。
     */
    public boolean isEnrolled(CourseEnrollment enrollment) {
        return enrollment != null && Integer.valueOf(STATUS_ACTIVE).equals(enrollment.getStatus());
    }

    public CourseEnrollment getEnrollment(Long userId, Long courseId) {
        return enrollmentMapper.selectOne(new LambdaQueryWrapper<CourseEnrollment>()
                .eq(CourseEnrollment::getUserId, userId)
                .eq(CourseEnrollment::getCourseId, courseId));
    }

    /**
     * 我的课程（排除已取消），进度按已完成课时实时计算。
     */
    public Page<EnrollmentVO> listMy(int page, int size, Long userId) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Page<CourseEnrollment> enrollmentPage = enrollmentMapper.selectPage(
                new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<CourseEnrollment>()
                        .eq(CourseEnrollment::getUserId, userId)
                        .ne(CourseEnrollment::getStatus, STATUS_CANCELLED)
                        .orderByDesc(CourseEnrollment::getUpdateTime));

        Page<EnrollmentVO> result = new Page<>(enrollmentPage.getCurrent(),
                enrollmentPage.getSize(), enrollmentPage.getTotal());
        List<CourseEnrollment> enrollments = enrollmentPage.getRecords();
        if (enrollments.isEmpty()) {
            result.setRecords(Collections.emptyList());
            return result;
        }

        List<Long> courseIds = enrollments.stream()
                .map(CourseEnrollment::getCourseId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, CourseInfo> courseMap = courseMapper.selectByIds(courseIds).stream()
                .collect(Collectors.toMap(CourseInfo::getId, Function.identity()));

        Map<Long, Long> finishedMap = progressMapper.selectList(new LambdaQueryWrapper<LearningProgress>()
                        .eq(LearningProgress::getUserId, userId)
                        .eq(LearningProgress::getFinished, 1)
                        .in(LearningProgress::getCourseId, courseIds))
                .stream()
                .collect(Collectors.groupingBy(LearningProgress::getCourseId, Collectors.counting()));

        List<EnrollmentVO> records = enrollments.stream().map(enrollment -> {
            CourseInfo course = courseMap.get(enrollment.getCourseId());
            EnrollmentVO vo = new EnrollmentVO();
            vo.setCourseId(enrollment.getCourseId());
            vo.setProgress(calculateProgress(course, finishedMap.getOrDefault(enrollment.getCourseId(), 0L),
                    enrollment.getProgress()));
            vo.setLastLessonId(enrollment.getLastLessonId());
            vo.setEnrollTime(enrollment.getEnrollTime());
            if (course != null) {
                vo.setCourseName(course.getName());
                vo.setSubtitle(course.getSubtitle());
                vo.setCoverImage(course.getCoverImage());
                vo.setPrice(course.getPrice());
                vo.setLessonCount(course.getLessonCount());
            }
            return vo;
        }).collect(Collectors.toList());

        result.setRecords(records);
        return result;
    }

    /**
     * 学习进度变化后同步报名记录（进度百分比、最后学习课时）。
     */
    @Transactional
    public void touchProgress(Long userId, Long courseId, int progress, Long lessonId) {
        CourseEnrollment enrollment = getEnrollment(userId, courseId);
        if (enrollment == null || !Integer.valueOf(STATUS_ACTIVE).equals(enrollment.getStatus())) {
            return;
        }
        enrollment.setProgress(progress);
        enrollment.setLastLessonId(lessonId);
        enrollmentMapper.updateById(enrollment);
    }

    private int calculateProgress(CourseInfo course, long finishedLessons, Integer fallback) {
        Integer total = course != null ? course.getLessonCount() : null;
        if (total == null || total <= 0) {
            return fallback != null ? fallback : 0;
        }
        return (int) Math.min(100, finishedLessons * 100 / total);
    }
}