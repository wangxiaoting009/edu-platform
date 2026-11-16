package com.eduplatform.course.dto;

import lombok.Data;

import java.util.List;

@Data
public class CourseDetailVO {

    private Long id;
    private Long teacherId;
    private String teacherName;
    private String teacherAvatar;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String subtitle;
    private String coverImage;
    private String description;
    private java.math.BigDecimal price;
    private java.math.BigDecimal originalPrice;
    private Integer lessonCount;
    private Integer totalDuration;
    private Integer difficulty;
    private Integer status;
    private Integer studentCount;
    private java.math.BigDecimal rating;
    private Integer ratingCount;
    private String tags;
    private Boolean enrolled;
    private Boolean favorited;
    private Integer progress;
    private Long lastLessonId;
    private List<ChapterVO> chapters;

    @Data
    public static class ChapterVO {
        private Long id;
        private String title;
        private Integer sortOrder;
        private Integer isFree;
        private List<LessonVO> lessons;
    }

    @Data
    public static class LessonVO {
        private Long id;
        private String title;
        private Integer type;
        private String videoUrl;
        private Integer duration;
        private Integer isFree;
    }
}
