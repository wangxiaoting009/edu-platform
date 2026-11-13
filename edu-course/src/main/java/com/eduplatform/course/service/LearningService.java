package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.LearningCourseVO;
import com.eduplatform.course.dto.ProgressReportRequest;
import com.eduplatform.course.entity.CourseChapter;
import com.eduplatform.course.entity.CourseEnrollment;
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
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 学习中心：课程大纲、解锁状态、进度上报
 */
@Service
@RequiredArgsConstructor
public class LearningService {

    private static final int LESSON_FREE = 1;
    private static final int PROGRESS_FINISHED = 1;

    /** 播放到课时总时长的 98% 视为学完；避免用固定秒数导致短视频被瞬间判完成 */
    private static final int FINISH_PERCENT = 98;

    private final CourseInfoMapper courseMapper;
    private final CourseChapterMapper chapterMapper;
    private final CourseLessonMapper lessonMapper;
    private final LearningProgressMapper progressMapper;
    private final EnrollmentService enrollmentService;

    /**
     * 学习页数据。未报名用户只能看到试看课时的视频地址。
     */
    public LearningCourseVO getLearningCourse(Long courseId, Long userId, boolean admin) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!Integer.valueOf(1).equals(course.getStatus()) && !admin && !course.getTeacherId().equals(userId)) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }

        boolean enrolled = enrollmentService.isEnrolled(userId, courseId);
        CourseEnrollment enrollment = userId != null ? enrollmentService.getEnrollment(userId, courseId) : null;

        List<CourseChapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<CourseChapter>()
                .eq(CourseChapter::getCourseId, courseId)
                .orderByAsc(CourseChapter::getSortOrder));

        List<CourseLesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, courseId)
                .orderByAsc(CourseLesson::getSortOrder));

        Map<Long, List<CourseLesson>> lessonsByChapter = lessons.stream()
                .collect(Collectors.groupingBy(CourseLesson::getChapterId));

        Map<Long, LearningProgress> progressMap = userId == null
                ? Collections.emptyMap()
                : progressMapper.selectList(new LambdaQueryWrapper<LearningProgress>()
                        .eq(LearningProgress::getUserId, userId)
                        .eq(LearningProgress::getCourseId, courseId))
                .stream()
                .collect(Collectors.toMap(LearningProgress::getLessonId, Function.identity()));

        LearningCourseVO vo = new LearningCourseVO();
        vo.setId(course.getId());
        vo.setName(course.getName());
        vo.setSubtitle(course.getSubtitle());
        vo.setCoverImage(course.getCoverImage());
        vo.setLessonCount(course.getLessonCount());
        vo.setTotalDuration(course.getTotalDuration());
        vo.setEnrolled(enrolled);
        vo.setProgress(calculateProgress(courseId, userId, enrollment));
        vo.setLastLessonId(enrollment != null ? enrollment.getLastLessonId() : null);

        List<LearningCourseVO.ChapterVO> chapterVOs = new ArrayList<>();
        for (CourseChapter chapter : chapters) {
            LearningCourseVO.ChapterVO chapterVO = new LearningCourseVO.ChapterVO();
            chapterVO.setId(chapter.getId());
            chapterVO.setTitle(chapter.getTitle());
            chapterVO.setSortOrder(chapter.getSortOrder());

            List<CourseLesson> chapterLessons = lessonsByChapter.getOrDefault(chapter.getId(), Collections.emptyList());
            List<LearningCourseVO.LessonVO> lessonVOs = new ArrayList<>();
            for (CourseLesson lesson : chapterLessons) {
                boolean free = Integer.valueOf(LESSON_FREE).equals(lesson.getIsFree());
                boolean unlocked = free || enrolled;
                LearningProgress progress = progressMap.get(lesson.getId());

                LearningCourseVO.LessonVO lessonVO = new LearningCourseVO.LessonVO();
                lessonVO.setId(lesson.getId());
                lessonVO.setTitle(lesson.getTitle());
                lessonVO.setType(lesson.getType());
                lessonVO.setDuration(lesson.getDuration());
                lessonVO.setIsFree(lesson.getIsFree());
                lessonVO.setUnlocked(unlocked);
                lessonVO.setVideoUrl(unlocked ? lesson.getVideoUrl() : null);
                lessonVO.setFinished(progress != null && Integer.valueOf(PROGRESS_FINISHED).equals(progress.getFinished()));
                lessonVO.setLastPosition(progress != null ? progress.getLastPosition() : 0);
                lessonVO.setWatchedSeconds(progress != null ? progress.getWatchedSeconds() : 0);
                lessonVOs.add(lessonVO);
            }
            chapterVO.setLessons(lessonVOs);
            chapterVOs.add(chapterVO);
        }
        vo.setChapters(chapterVOs);
        return vo;
    }

    /**
     * 上报学习进度，返回课程整体进度百分比。
     */
    @Transactional
    public int reportProgress(ProgressReportRequest request, Long userId) {
        CourseInfo course = courseMapper.selectById(request.getCourseId());
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }

        CourseLesson lesson = lessonMapper.selectById(request.getLessonId());
        if (lesson == null || !request.getCourseId().equals(lesson.getCourseId())) {
            throw new BusinessException(ResultCode.LESSON_NOT_FOUND);
        }

        if (!enrollmentService.isEnrolled(userId, request.getCourseId())) {
            throw new BusinessException(ResultCode.NOT_ENROLLED);
        }

        int position = request.getPosition() != null ? Math.max(request.getPosition(), 0) : 0;
        int duration = request.getDuration() != null ? Math.max(request.getDuration(), 0) : 0;
        int watched = request.getWatchedSeconds() != null ? Math.max(request.getWatchedSeconds(), 0) : position;
        boolean finished = Boolean.TRUE.equals(request.getFinished())
                || (duration > 0 && position > 0 && position * 100 >= duration * FINISH_PERCENT);

        LearningProgress progress = progressMapper.selectOne(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .eq(LearningProgress::getLessonId, lesson.getId()));

        if (progress == null) {
            progress = new LearningProgress();
            progress.setUserId(userId);
            progress.setCourseId(request.getCourseId());
            progress.setLessonId(lesson.getId());
            progress.setWatchedSeconds(watched);
            progress.setLastPosition(position);
            progress.setFinished(finished ? PROGRESS_FINISHED : 0);
            progressMapper.insert(progress);
        } else {
            progress.setWatchedSeconds(Math.max(progress.getWatchedSeconds() == null ? 0 : progress.getWatchedSeconds(), watched));
            progress.setLastPosition(Math.max(progress.getLastPosition() == null ? 0 : progress.getLastPosition(), position));
            if (finished) {
                progress.setFinished(PROGRESS_FINISHED);
            }
            progressMapper.updateById(progress);
        }

        int percent = calculateProgress(request.getCourseId(), userId, null);
        enrollmentService.touchProgress(userId, request.getCourseId(), percent, lesson.getId());
        return percent;
    }

    private int calculateProgress(Long courseId, Long userId, CourseEnrollment enrollment) {
        if (userId == null) {
            return 0;
        }
        Long total = lessonMapper.selectCount(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, courseId));
        if (total == null || total == 0) {
            return enrollment != null && enrollment.getProgress() != null ? enrollment.getProgress() : 0;
        }
        Long finished = progressMapper.selectCount(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .eq(LearningProgress::getCourseId, courseId)
                .eq(LearningProgress::getFinished, PROGRESS_FINISHED));
        long done = finished != null ? finished : 0L;
        return (int) Math.min(100, done * 100 / total);
    }
}