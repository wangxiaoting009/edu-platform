package com.eduplatform.course.dto;

import lombok.Data;

import java.util.List;

/**
 * 教师端课程内容（章节 + 课时）
 */
@Data
public class CourseContentVO {

    private Long courseId;

    private String courseName;

    private Integer status;

    private Integer lessonCount;

    private Integer totalDuration;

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
        private Long chapterId;
        private String title;
        private Integer type;
        private String videoUrl;
        private String documentUrl;
        private Integer duration;
        private Integer sortOrder;
        private Integer isFree;
        private Long fileSize;
    }
}