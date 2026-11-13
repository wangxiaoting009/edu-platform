package com.eduplatform.course.service;

import com.eduplatform.course.dto.ProgressReportRequest;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseLesson;
import com.eduplatform.course.entity.LearningProgress;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseLessonMapper;
import com.eduplatform.course.mapper.LearningProgressMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    private static final Long COURSE_ID = 101L;
    private static final Long LESSON_ID = 103L;
    private static final Long USER_ID = 10L;

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private CourseLessonMapper lessonMapper;

    @Mock
    private LearningProgressMapper progressMapper;

    @Mock
    private EnrollmentService enrollmentService;

    @InjectMocks
    private LearningService learningService;

    @BeforeEach
    void setUp() {
        CourseInfo course = new CourseInfo();
        course.setId(COURSE_ID);
        course.setStatus(1);
        when(courseMapper.selectById(COURSE_ID)).thenReturn(course);

        CourseLesson lesson = new CourseLesson();
        lesson.setId(LESSON_ID);
        lesson.setCourseId(COURSE_ID);
        when(lessonMapper.selectById(LESSON_ID)).thenReturn(lesson);

        when(enrollmentService.isEnrolled(USER_ID, COURSE_ID)).thenReturn(true);
        when(lessonMapper.selectCount(any())).thenReturn(2L);
    }

    @Test
    void shortDemoVideoIsNotFinishedAfterOneSecond() {
        when(progressMapper.selectCount(any())).thenReturn(0L);

        learningService.reportProgress(request(1, 5, false), USER_ID);

        LearningProgress saved = captureInserted();
        assertEquals(0, saved.getFinished());
        assertEquals(1, saved.getLastPosition());
    }

    @Test
    void explicitFinishedFlagMarksLessonFinished() {
        when(progressMapper.selectCount(any())).thenReturn(1L);

        int percent = learningService.reportProgress(request(3, 5, true), USER_ID);

        assertEquals(1, captureInserted().getFinished());
        assertEquals(50, percent);
    }

    @Test
    void playbackNearEndIsAutoFinished() {
        when(progressMapper.selectCount(any())).thenReturn(1L);

        learningService.reportProgress(request(5, 5, false), USER_ID);

        assertEquals(1, captureInserted().getFinished());
    }

    @Test
    void progressPercentIsReportedAndEnrollmentTouched() {
        when(progressMapper.selectCount(any())).thenReturn(1L);

        int percent = learningService.reportProgress(request(3, 5, true), USER_ID);

        assertEquals(50, percent);
        verify(enrollmentService).touchProgress(USER_ID, COURSE_ID, 50, LESSON_ID);
    }

    private ProgressReportRequest request(int position, int duration, boolean finished) {
        ProgressReportRequest request = new ProgressReportRequest();
        request.setCourseId(COURSE_ID);
        request.setLessonId(LESSON_ID);
        request.setPosition(position);
        request.setWatchedSeconds(position);
        request.setDuration(duration);
        request.setFinished(finished);
        return request;
    }

    private LearningProgress captureInserted() {
        ArgumentCaptor<LearningProgress> captor = ArgumentCaptor.forClass(LearningProgress.class);
        verify(progressMapper).insert(captor.capture());
        return captor.getValue();
    }
}