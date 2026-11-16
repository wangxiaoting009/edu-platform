package com.eduplatform.course.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 最近评价
 */
@Data
public class RecentReviewVO {

    private Long id;

    private Long courseId;

    private String courseName;

    private String userNickname;

    private Integer rating;

    private String content;

    private LocalDateTime createTime;
}