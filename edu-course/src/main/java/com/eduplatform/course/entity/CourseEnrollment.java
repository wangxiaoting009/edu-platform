package com.eduplatform.course.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 选课报名
 */
@Data
@TableName("course_enrollment")
public class CourseEnrollment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long courseId;

    /**
     * 0=已取消, 1=学习中
     */
    private Integer status;

    /**
     * 学习进度百分比 0-100
     */
    private Integer progress;

    private Long lastLessonId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime enrollTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}