package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的收藏列表项
 */
@Data
public class FavoriteVO {

    private Long courseId;

    private String courseName;

    private String subtitle;

    private String coverImage;

    private BigDecimal price;

    private Integer lessonCount;

    private Integer studentCount;

    private BigDecimal rating;

    private Integer ratingCount;

    private LocalDateTime favoritedAt;
}