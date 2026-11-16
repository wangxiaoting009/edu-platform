package com.eduplatform.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 课程审核意见
 */
@Data
public class AuditRequest {

    @NotBlank(message = "请填写驳回原因")
    @Size(max = 500, message = "审核意见最长 500 个字符")
    private String note;
}