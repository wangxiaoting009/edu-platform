package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程统计 / 审核列表使用的课程视图
 */
@Data
public class CourseStatVO {

    private Long id;

    private Long teacherId;

    private String teacherName;

    private String name;

    private String subtitle;

    private String coverImage;

    private BigDecimal price;

    private Integer lessonCount;

    private Integer studentCount;

    private BigDecimal rating;

    private Integer status;

    private String reviewNote;

    private LocalDateTime submitTime;

    private LocalDateTime updateTime;
}