package com.eduplatform.system.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端用户列表项（不含密码）
 */
@Data
public class AdminUserVO {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;

    private String role;

    private Integer status;

    private LocalDateTime lastLoginTime;

    private LocalDateTime createTime;
}