package com.eduplatform.course.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.CourseCreateRequest;
import com.eduplatform.course.dto.LessonRequest;
import com.eduplatform.course.entity.CourseChapter;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseLesson;
import com.eduplatform.course.mapper.CourseCategoryMapper;
import com.eduplatform.course.mapper.CourseChapterMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseLessonMapper;
import com.eduplatform.course.mapper.LearningProgressMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherCourseServiceTest {

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private CourseChapterMapper chapterMapper;

    @Mock
    private CourseLessonMapper lessonMapper;

    @Mock
    private CourseCategoryMapper categoryMapper;

    @Mock
    private LearningProgressMapper progressMapper;

    @Mock
    private EnrollmentService enrollmentService;

    @InjectMocks
    private CourseService courseService;

    @InjectMocks
    private TeacherCourseService teacherCourseService;

    @Test
    void publishWithoutContentThrowsBusinessException() {
        when(courseMapper.selectById(1L)).thenReturn(ownedCourse(10L));
        when(chapterMapper.selectCount(any())).thenReturn(0L);
        when(lessonMapper.selectCount(any())).thenReturn(0L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> courseService.publishCourse(1L, 10L, false));

        assertEquals(ResultCode.CONTENT_EMPTY.getCode(), exception.getCode());
    }

    @Test
    void teacherCannotUpdateOthersCourse() {
        when(courseMapper.selectById(1L)).thenReturn(ownedCourse(10L));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> courseService.updateCourse(1L, new CourseCreateRequest(), 99L, false));

        assertEquals(ResultCode.NO_PERMISSION.getCode(), exception.getCode());
    }

    @Test
    void createLessonRecalculatesCourseCounts() {
        CourseChapter chapter = new CourseChapter();
        chapter.setId(5L);
        chapter.setCourseId(1L);
        CourseLesson stored = new CourseLesson();
        stored.setDuration(600);

        when(chapterMapper.selectById(5L)).thenReturn(chapter);
        when(courseMapper.selectById(1L)).thenReturn(ownedCourse(10L));
        when(lessonMapper.selectList(any())).thenReturn(List.of(stored));

        LessonRequest request = new LessonRequest();
        request.setTitle("Lesson");
        request.setType(1);
        request.setDuration(600);

        teacherCourseService.createLesson(5L, request, 10L, false);

        verify(lessonMapper).insert(any(CourseLesson.class));
        verify(courseMapper).updateById(any(CourseInfo.class));
    }

    private CourseInfo ownedCourse(Long teacherId) {
        CourseInfo course = new CourseInfo();
        course.setId(1L);
        course.setTeacherId(teacherId);
        course.setStatus(0);
        return course;
    }
}