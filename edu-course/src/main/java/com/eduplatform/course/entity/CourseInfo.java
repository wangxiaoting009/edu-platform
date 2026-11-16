package com.eduplatform.course.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course_info")
public class CourseInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long teacherId;

    private Long categoryId;

    private String name;

    private String subtitle;

    private String coverImage;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer lessonCount;

    private Integer totalDuration;

    private Integer difficulty;

    private Integer status;

    /**
     * 审核意见（驳回时填写）
     */
    private String reviewNote;

    private LocalDateTime submitTime;

    private LocalDateTime reviewTime;

    private Integer studentCount;

    private BigDecimal rating;

    private Integer ratingCount;

    private String tags;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
