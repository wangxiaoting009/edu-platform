package com.eduplatform.course.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程评价
 */
@Data
public class ReviewVO {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private Integer rating;

    private String content;

    private LocalDateTime createTime;

    private Boolean mine;
}