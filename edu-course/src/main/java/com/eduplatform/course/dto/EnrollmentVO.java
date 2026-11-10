package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的课程列表项
 */
@Data
public class EnrollmentVO {

    private Long courseId;

    private String courseName;

    private String subtitle;

    private String coverImage;

    private BigDecimal price;

    private Integer lessonCount;

    private Integer progress;

    private Long lastLessonId;

    private LocalDateTime enrollTime;
}