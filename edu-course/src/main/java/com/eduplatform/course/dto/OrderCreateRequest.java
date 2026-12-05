package com.eduplatform.course.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单
 */
@Data
public class OrderCreateRequest {

    @NotNull(message = "课程ID不能为空")
    private Long courseId;
}