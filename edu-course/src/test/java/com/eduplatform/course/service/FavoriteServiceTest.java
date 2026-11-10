package com.eduplatform.course.service;

import com.eduplatform.course.entity.CourseFavorite;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseFavoriteMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private CourseFavoriteMapper favoriteMapper;

    @Mock
    private CourseInfoMapper courseMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    void addCreatesFavoriteWhenAbsent() {
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(favoriteMapper.selectOne(any())).thenReturn(null);

        favoriteService.add(1L, 10L);

        ArgumentCaptor<CourseFavorite> captor = ArgumentCaptor.forClass(CourseFavorite.class);
        verify(favoriteMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getUserId());
        assertEquals(1L, captor.getValue().getCourseId());
    }

    @Test
    void addIsIdempotent() {
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(favoriteMapper.selectOne(any())).thenReturn(new CourseFavorite());

        favoriteService.add(1L, 10L);

        verify(favoriteMapper, never()).insert(any(CourseFavorite.class));
    }

    @Test
    void isFavoritedReturnsTrueWhenRecordExists() {
        when(favoriteMapper.selectCount(any())).thenReturn(1L);

        assertTrue(favoriteService.isFavorited(10L, 1L));
    }

    private CourseInfo publishedCourse() {
        CourseInfo course = new CourseInfo();
        course.setId(1L);
        course.setStatus(1);
        return course;
    }
}