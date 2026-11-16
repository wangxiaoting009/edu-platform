package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端数据看板
 */
@Data
public class AdminDashboardVO {

    private long userCount;

    private long studentCount;

    private long teacherCount;

    private long courseCount;

    private long publishedCount;

    private long pendingCount;

    private long draftCount;

    private long enrollmentCount;

    private long reviewCount;

    private BigDecimal revenue;

    private List<DailyCountVO> trend;

    private List<CourseStatVO> pendingCourses;
}