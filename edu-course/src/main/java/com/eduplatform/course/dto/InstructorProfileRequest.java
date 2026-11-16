package com.eduplatform.course.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 讲师资料编辑
 */
@Data
public class InstructorProfileRequest {

    @Size(max = 64, message = "昵称最长 64 个字符")
    private String nickname;

    @Size(max = 64, message = "姓名最长 64 个字符")
    private String realName;

    @Size(max = 128, message = "头衔最长 128 个字符")
    private String title;

    @Size(max = 2000, message = "个人简介最长 2000 个字符")
    private String introduction;

    @Size(max = 2000, message = "成就最长 2000 个字符")
    private String achievements;

    @Size(max = 512, message = "头像地址过长")
    private String avatar;
}