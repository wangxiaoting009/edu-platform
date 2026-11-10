package com.eduplatform.system.dto;

import lombok.Data;

/**
 * 个人资料更新请求——只允许修改安全字段，防止越权修改角色/状态等
 */
@Data
public class UpdateProfileRequest {

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;
}