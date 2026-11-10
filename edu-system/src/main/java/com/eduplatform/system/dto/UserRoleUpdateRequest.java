package com.eduplatform.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 管理员调整用户角色
 */
@Data
public class UserRoleUpdateRequest {

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "STUDENT|TEACHER|ADMIN", message = "角色只能是 STUDENT/TEACHER/ADMIN")
    private String role;
}