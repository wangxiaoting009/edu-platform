package com.eduplatform.course.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 课时新增/编辑
 */
@Data
public class LessonRequest {

    @NotBlank(message = "课时标题不能为空")
    @Size(max = 255, message = "课时标题过长")
    private String title;

    /**
     * 1=视频, 2=文档, 3=直播回放
     */
    @Min(value = 1, message = "课时类型不合法")
    @Max(value = 3, message = "课时类型不合法")
    private Integer type;

    @Size(max = 512, message = "视频地址过长")
    private String videoUrl;

    @Size(max = 512, message = "文档地址过长")
    private String documentUrl;

    @Min(value = 0, message = "课时时长不能为负数")
    private Integer duration;

    private Integer sortOrder;

    /**
     * 0=付费, 1=免费
     */
    private Integer isFree;

    private Long fileSize;
}