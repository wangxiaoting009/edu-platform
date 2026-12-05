package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单视图
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long userId;

    private String userNickname;

    private Long courseId;

    private String courseName;

    private String coverImage;

    private Long teacherId;

    private BigDecimal amount;

    /**
     * 0=待支付 1=已支付 2=已取消
     */
    private Integer status;

    private String payMethod;

    private LocalDateTime payTime;

    private LocalDateTime createTime;
}