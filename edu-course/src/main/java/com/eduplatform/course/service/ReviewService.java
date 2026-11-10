package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.ReviewListVO;
import com.eduplatform.course.dto.ReviewRequest;
import com.eduplatform.course.dto.ReviewVO;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseReview;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseReviewMapper;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.service.UserBriefService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程评价
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final int MAX_RECORDS = 20;

    private final CourseReviewMapper reviewMapper;
    private final CourseInfoMapper courseMapper;
    private final EnrollmentService enrollmentService;
    private final UserBriefService userBriefService;

    public ReviewListVO list(Long courseId, Long currentUserId) {
        requirePublishedCourse(courseId);

        List<CourseReview> reviews = reviewMapper.selectList(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getCourseId, courseId)
                .orderByDesc(CourseReview::getCreateTime));

        Map<Long, UserBriefVO> userMap = userBriefService.getBriefs(
                reviews.stream().map(CourseReview::getUserId).collect(Collectors.toSet()));

        List<ReviewVO> records = reviews.stream()
                .limit(MAX_RECORDS)
                .map(review -> toVO(review, userMap.get(review.getUserId()), currentUserId))
                .collect(Collectors.toList());

        ReviewVO myReview = reviews.stream()
                .filter(review -> review.getUserId().equals(currentUserId))
                .findFirst()
                .map(review -> toVO(review, userMap.get(review.getUserId()), currentUserId))
                .orElse(null);

        ReviewListVO vo = new ReviewListVO();
        vo.setAverage(average(reviews));
        vo.setCount(reviews.size());
        vo.setMyReview(myReview);
        vo.setRecords(records);
        return vo;
    }

    @Transactional
    public void submit(Long courseId, ReviewRequest request, Long userId) {
        requirePublishedCourse(courseId);
        if (!enrollmentService.isEnrolled(userId, courseId)) {
            throw new BusinessException(ResultCode.NOT_ENROLLED);
        }

        CourseReview existing = reviewMapper.selectOne(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getUserId, userId)
                .eq(CourseReview::getCourseId, courseId));

        if (existing == null) {
            CourseReview review = new CourseReview();
            review.setUserId(userId);
            review.setCourseId(courseId);
            review.setRating(request.getRating());
            review.setContent(request.getContent());
            reviewMapper.insert(review);
        } else {
            existing.setRating(request.getRating());
            existing.setContent(request.getContent());
            reviewMapper.updateById(existing);
        }
        recomputeCourseRating(courseId);
    }

    @Transactional
    public void delete(Long courseId, Long userId) {
        reviewMapper.delete(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getUserId, userId)
                .eq(CourseReview::getCourseId, courseId));
        recomputeCourseRating(courseId);
    }

    private void recomputeCourseRating(Long courseId) {
        List<CourseReview> reviews = reviewMapper.selectList(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getCourseId, courseId));

        CourseInfo update = new CourseInfo();
        update.setId(courseId);
        update.setRatingCount(reviews.size());
        if (!reviews.isEmpty()) {
            update.setRating(average(reviews));
        }
        courseMapper.updateById(update);
    }

    private BigDecimal average(List<CourseReview> reviews) {
        if (reviews.isEmpty()) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        double average = reviews.stream()
                .mapToInt(review -> review.getRating() != null ? review.getRating() : 0)
                .average()
                .orElse(0);
        return BigDecimal.valueOf(average).setScale(1, RoundingMode.HALF_UP);
    }

    private ReviewVO toVO(CourseReview review, UserBriefVO user, Long currentUserId) {
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setUserId(review.getUserId());
        vo.setRating(review.getRating());
        vo.setContent(review.getContent());
        vo.setCreateTime(review.getCreateTime());
        vo.setMine(review.getUserId().equals(currentUserId));
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }
        return vo;
    }

    private void requirePublishedCourse(Long courseId) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null || !Integer.valueOf(1).equals(course.getStatus())) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
    }
}