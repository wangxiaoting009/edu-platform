package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.FavoriteVO;
import com.eduplatform.course.entity.CourseFavorite;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseFavoriteMapper;
import com.eduplatform.course.mapper.CourseInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 课程收藏
 */
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final CourseFavoriteMapper favoriteMapper;
    private final CourseInfoMapper courseMapper;

    public void add(Long courseId, Long userId) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null || !Integer.valueOf(1).equals(course.getStatus())) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        CourseFavorite existing = favoriteMapper.selectOne(new LambdaQueryWrapper<CourseFavorite>()
                .eq(CourseFavorite::getUserId, userId)
                .eq(CourseFavorite::getCourseId, courseId));
        if (existing != null) {
            return;
        }
        CourseFavorite favorite = new CourseFavorite();
        favorite.setUserId(userId);
        favorite.setCourseId(courseId);
        favoriteMapper.insert(favorite);
    }

    public void remove(Long courseId, Long userId) {
        favoriteMapper.delete(new LambdaQueryWrapper<CourseFavorite>()
                .eq(CourseFavorite::getUserId, userId)
                .eq(CourseFavorite::getCourseId, courseId));
    }

    public boolean isFavorited(Long userId, Long courseId) {
        if (userId == null) {
            return false;
        }
        return favoriteMapper.selectCount(new LambdaQueryWrapper<CourseFavorite>()
                .eq(CourseFavorite::getUserId, userId)
                .eq(CourseFavorite::getCourseId, courseId)) > 0;
    }

    public Page<FavoriteVO> listMy(int page, int size, Long userId) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Page<CourseFavorite> favoritePage = favoriteMapper.selectPage(
                new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<CourseFavorite>()
                        .eq(CourseFavorite::getUserId, userId)
                        .orderByDesc(CourseFavorite::getCreateTime));

        Page<FavoriteVO> result = new Page<>(favoritePage.getCurrent(),
                favoritePage.getSize(), favoritePage.getTotal());
        List<CourseFavorite> favorites = favoritePage.getRecords();
        if (favorites.isEmpty()) {
            result.setRecords(Collections.emptyList());
            return result;
        }

        List<Long> courseIds = favorites.stream()
                .map(CourseFavorite::getCourseId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, CourseInfo> courseMap = courseMapper.selectByIds(courseIds).stream()
                .collect(Collectors.toMap(CourseInfo::getId, Function.identity()));

        List<FavoriteVO> records = favorites.stream()
                .map(favorite -> toVO(favorite, courseMap.get(favorite.getCourseId())))
                .filter(vo -> vo != null)
                .collect(Collectors.toList());
        result.setRecords(records);
        return result;
    }

    private FavoriteVO toVO(CourseFavorite favorite, CourseInfo course) {
        if (course == null) {
            return null;
        }
        FavoriteVO vo = new FavoriteVO();
        vo.setCourseId(course.getId());
        vo.setCourseName(course.getName());
        vo.setSubtitle(course.getSubtitle());
        vo.setCoverImage(course.getCoverImage());
        vo.setPrice(course.getPrice());
        vo.setLessonCount(course.getLessonCount());
        vo.setStudentCount(course.getStudentCount());
        vo.setRating(course.getRating());
        vo.setRatingCount(course.getRatingCount());
        vo.setFavoritedAt(favorite.getCreateTime());
        return vo;
    }
}