package com.eduplatform.course.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学习进度上报
 */
@Data
public class ProgressReportRequest {

    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    @NotNull(message = "课时ID不能为空")
    private Long lessonId;

    /**
     * 当前播放位置（秒）
     */
    @Min(value = 0, message = "播放位置不能为负数")
    private Integer position;

    /**
     * 已观看秒数，不传时按 position 计算
     */
    @Min(value = 0, message = "观看时长不能为负数")
    private Integer watchedSeconds;

    /**
     * 课时总时长（秒），用于判断是否播放完成
     */
    @Min(value = 0, message = "课时时长不能为负数")
    private Integer duration;

    private Boolean finished;
}