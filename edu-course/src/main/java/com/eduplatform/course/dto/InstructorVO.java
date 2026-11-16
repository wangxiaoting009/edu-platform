package com.eduplatform.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 讲师主页
 */
@Data
public class InstructorVO {

    private Long userId;

    private String nickname;

    private String avatar;

    private String realName;

    private String title;

    private String introduction;

    private String achievements;

    private Integer fanCount;

    private BigDecimal rating;

    private Integer courseCount;

    private List<CourseStatVO> courses;
}