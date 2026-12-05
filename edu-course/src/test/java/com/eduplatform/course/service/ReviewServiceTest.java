package com.eduplatform.course.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.ReviewListVO;
import com.eduplatform.course.dto.ReviewRequest;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseReview;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseReviewMapper;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.service.UserBriefService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private CourseReviewMapper reviewMapper;

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private EnrollmentService enrollmentService;

    @Mock
    private UserBriefService userBriefService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void submitRejectsUserWhoDidNotEnroll() {
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(enrollmentService.isEnrolled(10L, 1L)).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> reviewService.submit(1L, request(5), 10L));

        assertEquals(ResultCode.NOT_ENROLLED.getCode(), exception.getCode());
        verify(reviewMapper, never()).insert(any(CourseReview.class));
    }

    @Test
    void submitCreatesReviewAndUpdatesCourseRating() {
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(enrollmentService.isEnrolled(10L, 1L)).thenReturn(true);
        when(reviewMapper.selectOne(any())).thenReturn(null);
        when(reviewMapper.selectMaps(any())).thenReturn(stat(1, "5.0"));

        reviewService.submit(1L, request(5), 10L);

        verify(reviewMapper).insert(any(CourseReview.class));
        ArgumentCaptor<CourseInfo> captor = ArgumentCaptor.forClass(CourseInfo.class);
        verify(courseMapper).updateById(captor.capture());
        assertEquals(1, captor.getValue().getRatingCount());
        assertEquals(0, captor.getValue().getRating().compareTo(new java.math.BigDecimal("5.0")));
    }

    @Test
    void listCalculatesAverageAndMyReview() {
        CourseReview mine = review(1L, 10L, 5);
        CourseReview other = review(2L, 20L, 4);
        when(courseMapper.selectById(1L)).thenReturn(publishedCourse());
        when(reviewMapper.selectList(any())).thenReturn(List.of(mine, other));
        when(reviewMapper.selectOne(any())).thenReturn(mine);
        when(reviewMapper.selectMaps(any())).thenReturn(stat(2, "4.5"));
        when(userBriefService.getBriefs(any())).thenReturn(Map.of(
                10L, new UserBriefVO(10L, "u1", "小明", null),
                20L, new UserBriefVO(20L, "u2", "小红", null)
        ));

        ReviewListVO result = reviewService.list(1L, 10L);

        assertEquals(2, result.getCount());
        assertEquals(0, result.getAverage().compareTo(new java.math.BigDecimal("4.5")));
        assertNotNull(result.getMyReview());
        assertEquals(2, result.getRecords().size());
    }

    private List<Map<String, Object>> stat(long count, String average) {
        Map<String, Object> row = new java.util.HashMap<>();
        row.put("count", count);
        row.put("avg", average == null ? null : new java.math.BigDecimal(average));
        return List.of(row);
    }

    private ReviewRequest request(int rating) {
        ReviewRequest request = new ReviewRequest();
        request.setRating(rating);
        request.setContent("很好");
        return request;
    }

    private CourseReview review(Long id, Long userId, int rating) {
        CourseReview review = new CourseReview();
        review.setId(id);
        review.setUserId(userId);
        review.setCourseId(1L);
        review.setRating(rating);
        review.setContent("很好");
        return review;
    }

    private CourseInfo publishedCourse() {
        CourseInfo course = new CourseInfo();
        course.setId(1L);
        course.setStatus(1);
        return course;
    }
}