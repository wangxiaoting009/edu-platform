package com.eduplatform.course.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 按天统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyCountVO {

    /**
     * yyyy-MM-dd
     */
    private String date;

    private long count;
}