package com.eduplatform.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 跨模块使用的用户简要信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBriefVO {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;
}