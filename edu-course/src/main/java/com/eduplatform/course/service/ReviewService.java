package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

        // 只取最新 20 条，平均分和总数交给数据库聚合
        List<CourseReview> reviews = reviewMapper.selectList(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getCourseId, courseId)
                .orderByDesc(CourseReview::getCreateTime)
                .last("LIMIT " + MAX_RECORDS));

        CourseReview myReviewEntity = currentUserId == null ? null
                : reviewMapper.selectOne(new LambdaQueryWrapper<CourseReview>()
                        .eq(CourseReview::getCourseId, courseId)
                        .eq(CourseReview::getUserId, currentUserId));

        Set<Long> userIds = reviews.stream()
                .map(CourseReview::getUserId)
                .collect(Collectors.toSet());
        if (myReviewEntity != null) {
            userIds.add(myReviewEntity.getUserId());
        }
        Map<Long, UserBriefVO> userMap = userBriefService.getBriefs(userIds);

        List<ReviewVO> records = reviews.stream()
                .map(review -> toVO(review, userMap.get(review.getUserId()), currentUserId))
                .collect(Collectors.toList());

        ReviewVO myReview = myReviewEntity == null
                ? null
                : toVO(myReviewEntity, userMap.get(myReviewEntity.getUserId()), currentUserId);

        Map<String, Object> stat = ratingStat(courseId);
        ReviewListVO vo = new ReviewListVO();
        vo.setAverage(toAverage(stat.get("avg")));
        vo.setCount(((Number) stat.get("count")).intValue());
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
        Map<String, Object> stat = ratingStat(courseId);
        int count = ((Number) stat.get("count")).intValue();

        CourseInfo update = new CourseInfo();
        update.setId(courseId);
        update.setRatingCount(count);
        // 评价全部删除时把评分归零，避免继续显示旧分数
        update.setRating(count == 0
                ? BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
                : toAverage(stat.get("avg")));
        courseMapper.updateById(update);
    }

    /**
     * 一次查询拿到评价总数和平均分。
     */
    private Map<String, Object> ratingStat(Long courseId) {
        List<Map<String, Object>> rows = reviewMapper.selectMaps(new QueryWrapper<CourseReview>()
                .select("COUNT(*) AS `count`", "AVG(rating) AS `avg`")
                .eq("course_id", courseId));
        if (rows.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("count", 0L);
            empty.put("avg", null);
            return empty;
        }
        return rows.get(0);
    }

    private BigDecimal toAverage(Object value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        BigDecimal avg = value instanceof BigDecimal decimal
                ? decimal
                : BigDecimal.valueOf(((Number) value).doubleValue());
        return avg.setScale(1, RoundingMode.HALF_UP);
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