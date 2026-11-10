package com.eduplatform.course.dto;

import lombok.Data;

import java.util.List;

/**
 * 学习页数据：章节、课时、解锁状态与学习进度
 */
@Data
public class LearningCourseVO {

    private Long id;

    private String name;

    private String subtitle;

    private String coverImage;

    private Integer lessonCount;

    private Integer totalDuration;

    private Boolean enrolled;

    private Integer progress;

    private Long lastLessonId;

    private List<ChapterVO> chapters;

    @Data
    public static class ChapterVO {
        private Long id;
        private String title;
        private Integer sortOrder;
        private List<LessonVO> lessons;
    }

    @Data
    public static class LessonVO {
        private Long id;
        private String title;
        private Integer type;
        private Integer duration;
        private Integer isFree;
        private Boolean unlocked;
        private String videoUrl;
        private Boolean finished;
        private Integer lastPosition;
        private Integer watchedSeconds;
    }
}