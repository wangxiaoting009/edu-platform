package com.eduplatform.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 章节新增/编辑
 */
@Data
public class ChapterRequest {

    @NotBlank(message = "章节标题不能为空")
    @Size(max = 255, message = "章节标题过长")
    private String title;

    private Integer sortOrder;

    /**
     * 0=付费, 1=免费
     */
    private Integer isFree;
}