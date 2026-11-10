package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程评价汇总
 */
@Data
public class ReviewListVO {

    private BigDecimal average;

    private Integer count;

    private ReviewVO myReview;

    private List<ReviewVO> records;
}