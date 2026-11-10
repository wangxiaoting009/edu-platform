package com.eduplatform.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseCreateRequest {

    @NotBlank(message = "课程名称不能为空")
    private String name;

    private String subtitle;

    private String coverImage;

    private String description;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer difficulty;

    private String tags;
}
