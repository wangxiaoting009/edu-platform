package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.ChapterRequest;
import com.eduplatform.course.dto.CourseContentVO;
import com.eduplatform.course.dto.LessonRequest;
import com.eduplatform.course.entity.CourseChapter;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseLesson;
import com.eduplatform.course.entity.LearningProgress;
import com.eduplatform.course.mapper.CourseChapterMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseLessonMapper;
import com.eduplatform.course.mapper.LearningProgressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教师端：课程内容管理
 */
@Service
@RequiredArgsConstructor
public class TeacherCourseService {

    private final CourseInfoMapper courseMapper;
    private final CourseChapterMapper chapterMapper;
    private final CourseLessonMapper lessonMapper;
    private final LearningProgressMapper progressMapper;

    /**
     * 教师只能看到自己的课程；管理员可以看到全部。
     */
    public Page<CourseInfo> listCourses(int page, int size, Integer status, Long userId, boolean admin) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<CourseInfo> wrapper = new LambdaQueryWrapper<>();
        if (!admin) {
            wrapper.eq(CourseInfo::getTeacherId, userId);
        }
        if (status != null) {
            wrapper.eq(CourseInfo::getStatus, status);
        }
        wrapper.orderByDesc(CourseInfo::getUpdateTime);
        return courseMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
    }

    public CourseInfo getCourseForEdit(Long courseId, Long userId, boolean admin) {
        return requireManageableCourse(courseId, userId, admin);
    }

    public CourseContentVO getContent(Long courseId, Long userId, boolean admin) {
        CourseInfo course = requireManageableCourse(courseId, userId, admin);

        List<CourseChapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<CourseChapter>()
                .eq(CourseChapter::getCourseId, courseId)
                .orderByAsc(CourseChapter::getSortOrder));
        List<CourseLesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, courseId)
                .orderByAsc(CourseLesson::getSortOrder));
        Map<Long, List<CourseLesson>> lessonsByChapter = lessons.stream()
                .collect(Collectors.groupingBy(CourseLesson::getChapterId));

        CourseContentVO vo = new CourseContentVO();
        vo.setCourseId(course.getId());
        vo.setCourseName(course.getName());
        vo.setStatus(course.getStatus());
        vo.setLessonCount(course.getLessonCount());
        vo.setTotalDuration(course.getTotalDuration());

        List<CourseContentVO.ChapterVO> chapterVOs = new ArrayList<>();
        for (CourseChapter chapter : chapters) {
            CourseContentVO.ChapterVO chapterVO = new CourseContentVO.ChapterVO();
            chapterVO.setId(chapter.getId());
            chapterVO.setTitle(chapter.getTitle());
            chapterVO.setSortOrder(chapter.getSortOrder());
            chapterVO.setIsFree(chapter.getIsFree());

            List<CourseContentVO.LessonVO> lessonVOs = new ArrayList<>();
            for (CourseLesson lesson : lessonsByChapter.getOrDefault(chapter.getId(), Collections.emptyList())) {
                CourseContentVO.LessonVO lessonVO = new CourseContentVO.LessonVO();
                lessonVO.setId(lesson.getId());
                lessonVO.setChapterId(lesson.getChapterId());
                lessonVO.setTitle(lesson.getTitle());
                lessonVO.setType(lesson.getType());
                lessonVO.setVideoUrl(lesson.getVideoUrl());
                lessonVO.setDocumentUrl(lesson.getDocumentUrl());
                lessonVO.setDuration(lesson.getDuration());
                lessonVO.setSortOrder(lesson.getSortOrder());
                lessonVO.setIsFree(lesson.getIsFree());
                lessonVO.setFileSize(lesson.getFileSize());
                lessonVOs.add(lessonVO);
            }
            chapterVO.setLessons(lessonVOs);
            chapterVOs.add(chapterVO);
        }
        vo.setChapters(chapterVOs);
        return vo;
    }

    @Transactional
    public Long createChapter(Long courseId, ChapterRequest request, Long userId, boolean admin) {
        requireManageableCourse(courseId, userId, admin);

        CourseChapter chapter = new CourseChapter();
        chapter.setCourseId(courseId);
        chapter.setTitle(request.getTitle());
        chapter.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        chapter.setIsFree(request.getIsFree() != null ? request.getIsFree() : 0);
        chapterMapper.insert(chapter);
        return chapter.getId();
    }

    public void updateChapter(Long chapterId, ChapterRequest request, Long userId, boolean admin) {
        CourseChapter chapter = requireChapter(chapterId);
        requireManageableCourse(chapter.getCourseId(), userId, admin);

        chapter.setTitle(request.getTitle());
        if (request.getSortOrder() != null) {
            chapter.setSortOrder(request.getSortOrder());
        }
        if (request.getIsFree() != null) {
            chapter.setIsFree(request.getIsFree());
        }
        chapterMapper.updateById(chapter);
    }

    @Transactional
    public void deleteChapter(Long chapterId, Long userId, boolean admin) {
        CourseChapter chapter = requireChapter(chapterId);
        requireManageableCourse(chapter.getCourseId(), userId, admin);

        List<CourseLesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getChapterId, chapterId));
        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(CourseLesson::getId).toList();
            progressMapper.delete(new LambdaQueryWrapper<LearningProgress>()
                    .in(LearningProgress::getLessonId, lessonIds));
        }
        lessonMapper.delete(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getChapterId, chapterId));
        chapterMapper.deleteById(chapterId);
        recalculateCourse(chapter.getCourseId());
    }

    @Transactional
    public Long createLesson(Long chapterId, LessonRequest request, Long userId, boolean admin) {
        CourseChapter chapter = requireChapter(chapterId);
        requireManageableCourse(chapter.getCourseId(), userId, admin);

        CourseLesson lesson = new CourseLesson();
        lesson.setChapterId(chapterId);
        lesson.setCourseId(chapter.getCourseId());
        applyLessonRequest(lesson, request);
        lessonMapper.insert(lesson);
        recalculateCourse(chapter.getCourseId());
        return lesson.getId();
    }

    @Transactional
    public void updateLesson(Long lessonId, LessonRequest request, Long userId, boolean admin) {
        CourseLesson lesson = requireLesson(lessonId);
        requireManageableCourse(lesson.getCourseId(), userId, admin);

        applyLessonRequest(lesson, request);
        lessonMapper.updateById(lesson);
        recalculateCourse(lesson.getCourseId());
    }

    @Transactional
    public void deleteLesson(Long lessonId, Long userId, boolean admin) {
        CourseLesson lesson = requireLesson(lessonId);
        requireManageableCourse(lesson.getCourseId(), userId, admin);

        progressMapper.delete(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getLessonId, lessonId));
        lessonMapper.deleteById(lessonId);
        recalculateCourse(lesson.getCourseId());
    }

    /**
     * 重新统计课程课时数与总时长，保证课程列表/详情的数据一致。
     */
    public void recalculateCourse(Long courseId) {
        List<CourseLesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, courseId));
        int totalDuration = lessons.stream()
                .mapToInt(lesson -> lesson.getDuration() != null ? lesson.getDuration() : 0)
                .sum();
        CourseInfo update = new CourseInfo();
        update.setId(courseId);
        update.setLessonCount(lessons.size());
        update.setTotalDuration(totalDuration);
        courseMapper.updateById(update);
    }

    private void applyLessonRequest(CourseLesson lesson, LessonRequest request) {
        lesson.setTitle(request.getTitle());
        lesson.setType(request.getType() != null ? request.getType() : 1);
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setDocumentUrl(request.getDocumentUrl());
        lesson.setDuration(request.getDuration() != null ? request.getDuration() : 0);
        lesson.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        lesson.setIsFree(request.getIsFree() != null ? request.getIsFree() : 0);
        lesson.setFileSize(request.getFileSize() != null ? request.getFileSize() : 0L);
    }

    private CourseInfo requireManageableCourse(Long courseId, Long userId, boolean admin) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!admin && !course.getTeacherId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        return course;
    }

    private CourseChapter requireChapter(Long chapterId) {
        CourseChapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BusinessException(ResultCode.CHAPTER_NOT_FOUND);
        }
        return chapter;
    }

    private CourseLesson requireLesson(Long lessonId) {
        CourseLesson lesson = lessonMapper.selectById(lessonId);
        if (lesson == null) {
            throw new BusinessException(ResultCode.LESSON_NOT_FOUND);
        }
        return lesson;
    }
}