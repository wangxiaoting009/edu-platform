package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.course.dto.AdminDashboardVO;
import com.eduplatform.course.dto.CourseStatVO;
import com.eduplatform.course.dto.DailyCountVO;
import com.eduplatform.course.dto.RecentReviewVO;
import com.eduplatform.course.dto.TeacherDashboardVO;
import com.eduplatform.course.entity.CourseEnrollment;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseOrder;
import com.eduplatform.course.entity.CourseReview;
import com.eduplatform.course.mapper.CourseEnrollmentMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseReviewMapper;
import com.eduplatform.course.mapper.DashboardStatMapper;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.service.UserBriefService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 教师端 / 管理端数据看板
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PUBLISHED = 1;
    private static final int STATUS_PENDING = 3;
    private static final int STATUS_REJECTED = 4;
    private static final int TREND_DAYS = 7;

    private final CourseInfoMapper courseMapper;
    private final CourseEnrollmentMapper enrollmentMapper;
    private final CourseReviewMapper reviewMapper;
    private final DashboardStatMapper dashboardStatMapper;
    private final UserBriefService userBriefService;
    private final OrderService orderService;

    public TeacherDashboardVO teacherDashboard(Long teacherId) {
        List<CourseInfo> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getTeacherId, teacherId));
        TeacherDashboardVO vo = new TeacherDashboardVO();
        vo.setCourseCount(courses.size());
        vo.setPublishedCount(countByStatus(courses, STATUS_PUBLISHED));
        vo.setPendingCount(countByStatus(courses, STATUS_PENDING));
        vo.setDraftCount(countByStatus(courses, STATUS_DRAFT));
        vo.setRejectedCount(countByStatus(courses, STATUS_REJECTED));
        vo.setStudentCount(courses.stream()
                .mapToLong(course -> course.getStudentCount() != null ? course.getStudentCount() : 0L)
                .sum());
        List<Long> courseIds = courses.stream().map(CourseInfo::getId).toList();
        vo.setRevenue(orderService.sumPaidAmount(courseIds));
        vo.setAvgRating(averageRating(courses));

        if (courseIds.isEmpty()) {
            vo.setTrend(emptyTrend());
            vo.setTopCourses(List.of());
            vo.setRecentReviews(List.of());
            return vo;
        }

        vo.setTrend(enrollmentTrend(courseIds));
        vo.setNewStudents7d(sumCount(vo.getTrend()));
        vo.setReviewCount(reviewMapper.selectCount(new LambdaQueryWrapper<CourseReview>()
                .in(CourseReview::getCourseId, courseIds)));
        vo.setTopCourses(courses.stream()
                .sorted(Comparator.comparingInt((CourseInfo course) ->
                        course.getStudentCount() != null ? course.getStudentCount() : 0).reversed())
                .limit(5)
                .map(this::toStat)
                .collect(Collectors.toList()));
        vo.setRecentReviews(recentReviews(courseIds, courses));
        return vo;
    }

    public AdminDashboardVO adminDashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();

        // 九个统计合并为一条 SQL，避免连续多次全表 count
        Map<String, Object> summary = dashboardStatMapper.adminSummary("STUDENT", "TEACHER",
                STATUS_PUBLISHED, STATUS_PENDING, STATUS_DRAFT, CourseOrder.STATUS_PAID);
        vo.setUserCount(longValue(summary.get("userCount")));
        vo.setStudentCount(longValue(summary.get("studentCount")));
        vo.setTeacherCount(longValue(summary.get("teacherCount")));
        vo.setCourseCount(longValue(summary.get("courseCount")));
        vo.setPublishedCount(longValue(summary.get("publishedCount")));
        vo.setPendingCount(longValue(summary.get("pendingCount")));
        vo.setDraftCount(longValue(summary.get("draftCount")));
        vo.setEnrollmentCount(longValue(summary.get("enrollmentCount")));
        vo.setReviewCount(longValue(summary.get("reviewCount")));
        vo.setRevenue(toAmount(summary.get("revenue")));

        vo.setTrend(enrollmentTrend(null));

        List<CourseInfo> pending = courseMapper.selectList(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getStatus, STATUS_PENDING)
                .orderByAsc(CourseInfo::getSubmitTime)
                .last("LIMIT 5"));
        vo.setPendingCourses(withTeacherNames(pending));
        return vo;
    }

    private long longValue(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }

    private BigDecimal toAmount(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }

    public List<CourseStatVO> withTeacherNames(List<CourseInfo> courses) {
        if (courses.isEmpty()) {
            return List.of();
        }
        List<Long> teacherIds = courses.stream()
                .map(CourseInfo::getTeacherId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, UserBriefVO> briefs = userBriefService.getBriefs(teacherIds);
        return courses.stream().map(course -> {
            CourseStatVO stat = toStat(course);
            UserBriefVO brief = briefs.get(course.getTeacherId());
            if (brief != null) {
                stat.setTeacherName(brief.getNickname() != null ? brief.getNickname() : brief.getUsername());
            }
            return stat;
        }).collect(Collectors.toList());
    }

    public CourseStatVO toStat(CourseInfo course) {
        CourseStatVO stat = new CourseStatVO();
        stat.setId(course.getId());
        stat.setTeacherId(course.getTeacherId());
        stat.setName(course.getName());
        stat.setSubtitle(course.getSubtitle());
        stat.setCoverImage(course.getCoverImage());
        stat.setPrice(course.getPrice());
        stat.setLessonCount(course.getLessonCount());
        stat.setStudentCount(course.getStudentCount());
        stat.setRating(course.getRating());
        stat.setStatus(course.getStatus());
        stat.setReviewNote(course.getReviewNote());
        stat.setSubmitTime(course.getSubmitTime());
        stat.setUpdateTime(course.getUpdateTime());
        return stat;
    }

    private long countByStatus(List<CourseInfo> courses, int status) {
        return courses.stream().filter(course -> Integer.valueOf(status).equals(course.getStatus())).count();
    }

    private BigDecimal averageRating(List<CourseInfo> courses) {
        List<BigDecimal> ratings = courses.stream()
                .map(CourseInfo::getRating)
                .filter(rating -> rating != null && rating.compareTo(BigDecimal.ZERO) > 0)
                .toList();
        if (ratings.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
    }

    /**
     * 按天统计报名人数。直接让数据库 GROUP BY，避免把明细全部查回内存。
     */
    private List<DailyCountVO> enrollmentTrend(List<Long> courseIds) {
        LocalDate start = LocalDate.now().minusDays(TREND_DAYS - 1);
        List<DailyCountVO> trend = emptyTrend();

        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.select("DATE_FORMAT(enroll_time, '%Y-%m-%d') AS `date`", "COUNT(*) AS `count`")
                .ge("enroll_time", start.atStartOfDay());
        if (courseIds != null && !courseIds.isEmpty()) {
            wrapper.in("course_id", courseIds);
        }
        wrapper.groupBy("DATE_FORMAT(enroll_time, '%Y-%m-%d')");

        Map<String, Long> counted = enrollmentMapper.selectMaps(wrapper).stream()
                .collect(Collectors.toMap(
                        row -> String.valueOf(row.get("date")),
                        row -> ((Number) row.get("count")).longValue()));
        trend.forEach(item -> item.setCount(counted.getOrDefault(item.getDate(), 0L)));
        return trend;
    }

    private List<DailyCountVO> emptyTrend() {
        List<DailyCountVO> trend = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(TREND_DAYS - 1);
        for (int i = 0; i < TREND_DAYS; i++) {
            trend.add(new DailyCountVO(start.plusDays(i).toString(), 0L));
        }
        return trend;
    }

    private long sumCount(List<DailyCountVO> trend) {
        return trend.stream().mapToLong(DailyCountVO::getCount).sum();
    }

    private List<RecentReviewVO> recentReviews(List<Long> courseIds, List<CourseInfo> courses) {
        Map<Long, String> courseNames = courses.stream()
                .collect(Collectors.toMap(CourseInfo::getId, CourseInfo::getName, (left, right) -> left));
        Page<CourseReview> page = reviewMapper.selectPage(new Page<>(1, 5),
                new LambdaQueryWrapper<CourseReview>()
                        .in(CourseReview::getCourseId, courseIds)
                        .orderByDesc(CourseReview::getCreateTime));
        List<CourseReview> reviews = page.getRecords();
        Map<Long, UserBriefVO> briefs = userBriefService.getBriefs(
                reviews.stream().map(CourseReview::getUserId).filter(Objects::nonNull).distinct().toList());
        return reviews.stream().map(review -> {
            RecentReviewVO vo = new RecentReviewVO();
            vo.setId(review.getId());
            vo.setCourseId(review.getCourseId());
            vo.setCourseName(courseNames.get(review.getCourseId()));
            vo.setRating(review.getRating());
            vo.setContent(review.getContent());
            vo.setCreateTime(review.getCreateTime());
            UserBriefVO brief = briefs.get(review.getUserId());
            if (brief != null) {
                vo.setUserNickname(brief.getNickname() != null ? brief.getNickname() : brief.getUsername());
            }
            return vo;
        }).collect(Collectors.toList());
    }
}