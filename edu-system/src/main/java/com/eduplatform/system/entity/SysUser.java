package com.eduplatform.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    private String password;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;

    private String role;

    private Integer status;

    /**
     * 连续登录失败次数
     */
    private Integer loginFailCount;

    /**
     * 账号锁定截止时间
     */
    private LocalDateTime lockUntil;

    /**
     * Token 版本，修改密码/角色/状态时递增，旧 token 随之失效
     */
    private Integer tokenVersion;

    private LocalDateTime lastLoginTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
