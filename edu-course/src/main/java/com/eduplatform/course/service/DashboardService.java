package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.course.dto.AdminDashboardVO;
import com.eduplatform.course.dto.CourseStatVO;
import com.eduplatform.course.dto.DailyCountVO;
import com.eduplatform.course.dto.RecentReviewVO;
import com.eduplatform.course.dto.TeacherDashboardVO;
import com.eduplatform.course.entity.CourseEnrollment;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseReview;
import com.eduplatform.course.mapper.CourseEnrollmentMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseReviewMapper;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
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
    private final SysUserMapper userMapper;
    private final UserBriefService userBriefService;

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
        vo.setRevenue(sumRevenue(courses));
        vo.setAvgRating(averageRating(courses));

        List<Long> courseIds = courses.stream().map(CourseInfo::getId).toList();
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
        vo.setUserCount(userMapper.selectCount(null));
        vo.setStudentCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "STUDENT")));
        vo.setTeacherCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "TEACHER")));
        vo.setCourseCount(courseMapper.selectCount(null));
        vo.setPublishedCount(courseMapper.selectCount(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getStatus, STATUS_PUBLISHED)));
        vo.setPendingCount(courseMapper.selectCount(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getStatus, STATUS_PENDING)));
        vo.setDraftCount(courseMapper.selectCount(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getStatus, STATUS_DRAFT)));
        vo.setEnrollmentCount(enrollmentMapper.selectCount(null));
        vo.setReviewCount(reviewMapper.selectCount(null));

        List<CourseInfo> allCourses = courseMapper.selectList(null);
        vo.setRevenue(sumRevenue(allCourses));
        vo.setTrend(enrollmentTrend(null));

        List<CourseInfo> pending = courseMapper.selectList(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getStatus, STATUS_PENDING)
                .orderByAsc(CourseInfo::getSubmitTime)
                .last("LIMIT 5"));
        vo.setPendingCourses(withTeacherNames(pending));
        return vo;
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

    private BigDecimal sumRevenue(List<CourseInfo> courses) {
        return courses.stream()
                .map(course -> {
                    BigDecimal price = course.getPrice() != null ? course.getPrice() : BigDecimal.ZERO;
                    int students = course.getStudentCount() != null ? course.getStudentCount() : 0;
                    return price.multiply(BigDecimal.valueOf(students));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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

    private List<DailyCountVO> enrollmentTrend(List<Long> courseIds) {
        LocalDate start = LocalDate.now().minusDays(TREND_DAYS - 1);
        List<DailyCountVO> trend = emptyTrend();
        LambdaQueryWrapper<CourseEnrollment> wrapper = new LambdaQueryWrapper<CourseEnrollment>()
                .ge(CourseEnrollment::getEnrollTime, start.atStartOfDay());
        if (courseIds != null) {
            wrapper.in(CourseEnrollment::getCourseId, courseIds);
        }
        List<CourseEnrollment> enrollments = enrollmentMapper.selectList(wrapper);
        Map<String, Long> counted = enrollments.stream()
                .filter(enrollment -> enrollment.getEnrollTime() != null)
                .collect(Collectors.groupingBy(
                        enrollment -> enrollment.getEnrollTime().toLocalDate().toString(),
                        Collectors.counting()));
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