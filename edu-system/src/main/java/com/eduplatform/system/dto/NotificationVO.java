package com.eduplatform.system.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {

    private Long id;

    private String type;

    private String title;

    private String content;

    private String link;

    private Boolean read;

    private LocalDateTime createTime;
}