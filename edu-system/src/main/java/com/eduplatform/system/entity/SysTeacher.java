package com.eduplatform.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("sys_teacher")
public class SysTeacher {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String realName;

    private String title;

    private String introduction;

    private String achievements;

    private Integer fanCount;

    private Integer courseCount;

    private BigDecimal rating;
}
