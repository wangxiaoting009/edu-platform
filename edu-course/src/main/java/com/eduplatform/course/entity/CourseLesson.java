package com.eduplatform.course.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("course_lesson")
public class CourseLesson {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long chapterId;

    private Long courseId;

    private String title;

    private Integer type;

    private String videoUrl;

    private String documentUrl;

    private Integer duration;

    private Long fileSize;

    private Integer sortOrder;

    private Integer isFree;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
