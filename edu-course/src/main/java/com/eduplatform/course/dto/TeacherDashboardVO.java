package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教师工作台数据看板
 */
@Data
public class TeacherDashboardVO {

    private long courseCount;

    private long publishedCount;

    private long pendingCount;

    private long draftCount;

    private long rejectedCount;

    /**
     * 累计学员（课程 studentCount 之和，含历史数据）
     */
    private long studentCount;

    /**
     * 近 7 天新增报名
     */
    private long newStudents7d;

    /**
     * 累计收入（课程价格 × 学员数，演示用估算值）
     */
    private BigDecimal revenue;

    private BigDecimal avgRating;

    private long reviewCount;

    private List<DailyCountVO> trend;

    private List<CourseStatVO> topCourses;

    private List<RecentReviewVO> recentReviews;
}