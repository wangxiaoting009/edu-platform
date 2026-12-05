package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.CourseCreateRequest;
import com.eduplatform.course.dto.CourseDetailVO;
import com.eduplatform.course.entity.*;
import com.eduplatform.course.mapper.*;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.service.NotificationService;
import com.eduplatform.system.service.UserBriefService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private static final int LESSON_FREE = 1;

    private final CourseInfoMapper courseMapper;
    private final CourseCategoryMapper categoryMapper;
    private final CourseChapterMapper chapterMapper;
    private final CourseLessonMapper lessonMapper;
    private final CourseEnrollmentMapper enrollmentMapper;
    private final LearningProgressMapper progressMapper;
    private final CourseFavoriteMapper favoriteMapper;
    private final CourseReviewMapper reviewMapper;
    private final EnrollmentService enrollmentService;
    private final FavoriteService favoriteService;
    private final NotificationService notificationService;
    private final UserBriefService userBriefService;

    public Page<CourseInfo> listCourses(int page, int size, Long categoryId, String keyword, String sort,
                                        String priceType, Integer difficulty) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<CourseInfo> pageParam = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<CourseInfo> wrapper = new LambdaQueryWrapper<>();
        // 列表页不需要富文本介绍，避免把大字段传给前端
        wrapper.select(CourseInfo.class, field -> !"description".equals(field.getColumn()));
        wrapper.eq(CourseInfo::getStatus, 1);
        if (categoryId != null) {
            List<Long> ids = new ArrayList<>();
            ids.add(categoryId);
            List<CourseCategory> children = categoryMapper.selectList(
                    new LambdaQueryWrapper<CourseCategory>().eq(CourseCategory::getParentId, categoryId));
            children.forEach(c -> ids.add(c.getId()));
            wrapper.in(CourseInfo::getCategoryId, ids);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(query -> query.like(CourseInfo::getName, keyword)
                    .or()
                    .like(CourseInfo::getSubtitle, keyword)
                    .or()
                    .like(CourseInfo::getTags, keyword));
        }
        if ("free".equals(priceType)) {
            wrapper.le(CourseInfo::getPrice, BigDecimal.ZERO);
        } else if ("paid".equals(priceType)) {
            wrapper.gt(CourseInfo::getPrice, BigDecimal.ZERO);
        }
        if (difficulty != null) {
            wrapper.eq(CourseInfo::getDifficulty, difficulty);
        }
        if ("popular".equals(sort)) {
            wrapper.orderByDesc(CourseInfo::getStudentCount);
        } else if ("rating".equals(sort)) {
            wrapper.orderByDesc(CourseInfo::getRating);
        } else {
            wrapper.orderByDesc(CourseInfo::getCreateTime);
        }
        return courseMapper.selectPage(pageParam, wrapper);
    }

    public CourseDetailVO getCourseDetail(Long id, Long userId, boolean admin) {
        CourseInfo course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!Integer.valueOf(1).equals(course.getStatus()) && !admin && !course.getTeacherId().equals(userId)) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }

        boolean enrolled = enrollmentService.isEnrolled(userId, id);
        CourseEnrollment enrollment = userId != null ? enrollmentService.getEnrollment(userId, id) : null;

        CourseDetailVO vo = new CourseDetailVO();
        vo.setId(course.getId());
        vo.setTeacherId(course.getTeacherId());
        UserBriefVO teacher = userBriefService.getBrief(course.getTeacherId());
        if (teacher != null) {
            vo.setTeacherName(teacher.getNickname() != null ? teacher.getNickname() : teacher.getUsername());
            vo.setTeacherAvatar(teacher.getAvatar());
        }
        vo.setCategoryId(course.getCategoryId());
        vo.setName(course.getName());
        vo.setSubtitle(course.getSubtitle());
        vo.setCoverImage(course.getCoverImage());
        vo.setDescription(course.getDescription());
        vo.setPrice(course.getPrice());
        vo.setOriginalPrice(course.getOriginalPrice());
        vo.setLessonCount(course.getLessonCount());
        vo.setTotalDuration(course.getTotalDuration());
        vo.setDifficulty(course.getDifficulty());
        vo.setStatus(course.getStatus());
        vo.setStudentCount(course.getStudentCount());
        vo.setRating(course.getRating());
        vo.setRatingCount(course.getRatingCount());
        vo.setTags(course.getTags());
        vo.setEnrolled(enrolled);
        vo.setFavorited(favoriteService.isFavorited(userId, id));
        vo.setProgress(enrollment != null && enrollment.getProgress() != null ? enrollment.getProgress() : 0);
        vo.setLastLessonId(enrollment != null ? enrollment.getLastLessonId() : null);

        CourseCategory category = categoryMapper.selectById(course.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        List<CourseChapter> chapters = chapterMapper.selectList(
                new LambdaQueryWrapper<CourseChapter>()
                        .eq(CourseChapter::getCourseId, id)
                        .orderByAsc(CourseChapter::getSortOrder)
        );

        List<CourseLesson> allLessons = lessonMapper.selectList(
                new LambdaQueryWrapper<CourseLesson>()
                        .eq(CourseLesson::getCourseId, id)
                        .orderByAsc(CourseLesson::getSortOrder)
        );
        Map<Long, List<CourseLesson>> lessonsByChapter = allLessons.stream()
                .collect(Collectors.groupingBy(CourseLesson::getChapterId));

        List<CourseDetailVO.ChapterVO> chapterVOs = chapters.stream().map(ch -> {
            CourseDetailVO.ChapterVO chVo = new CourseDetailVO.ChapterVO();
            chVo.setId(ch.getId());
            chVo.setTitle(ch.getTitle());
            chVo.setSortOrder(ch.getSortOrder());
            chVo.setIsFree(ch.getIsFree());

            List<CourseLesson> lessons = lessonsByChapter.getOrDefault(ch.getId(), Collections.emptyList());
            List<CourseDetailVO.LessonVO> lessonVOs = lessons.stream().map(l -> {
                CourseDetailVO.LessonVO lVo = new CourseDetailVO.LessonVO();
                lVo.setId(l.getId());
                lVo.setTitle(l.getTitle());
                lVo.setType(l.getType());
                boolean free = Integer.valueOf(LESSON_FREE).equals(l.getIsFree());
                // 试看课时或已报名用户才返回视频地址
                lVo.setVideoUrl(free || enrolled ? l.getVideoUrl() : null);
                lVo.setDuration(l.getDuration());
                lVo.setIsFree(l.getIsFree());
                return lVo;
            }).collect(Collectors.toList());

            chVo.setLessons(lessonVOs);
            return chVo;
        }).collect(Collectors.toList());

        vo.setChapters(chapterVOs);
        return vo;
    }

    @Transactional
    public Long createCourse(CourseCreateRequest request, Long teacherId) {
        CourseInfo course = new CourseInfo();
        course.setTeacherId(teacherId);
        course.setCategoryId(request.getCategoryId());
        course.setName(request.getName());
        course.setSubtitle(request.getSubtitle());
        course.setCoverImage(request.getCoverImage());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice() != null ? request.getPrice() : java.math.BigDecimal.ZERO);
        course.setOriginalPrice(request.getOriginalPrice());
        course.setDifficulty(request.getDifficulty() != null ? request.getDifficulty() : 1);
        course.setStatus(0);
        course.setTags(request.getTags());
        courseMapper.insert(course);
        return course.getId();
    }

    public void updateCourse(Long id, CourseCreateRequest request, Long teacherId, boolean admin) {
        CourseInfo course = requireManageable(id, teacherId, admin);
        course.setCategoryId(request.getCategoryId());
        course.setName(request.getName());
        course.setSubtitle(request.getSubtitle());
        course.setCoverImage(request.getCoverImage());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setOriginalPrice(request.getOriginalPrice());
        course.setDifficulty(request.getDifficulty());
        course.setTags(request.getTags());
        courseMapper.updateById(course);
    }

    @Transactional
    public void publishCourse(Long id, Long teacherId, boolean admin) {
        CourseInfo course = requireManageable(id, teacherId, admin);
        Long chapters = chapterMapper.selectCount(new LambdaQueryWrapper<CourseChapter>()
                .eq(CourseChapter::getCourseId, id));
        Long lessons = lessonMapper.selectCount(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, id));
        if (chapters == null || chapters == 0 || lessons == null || lessons == 0) {
            throw new BusinessException(ResultCode.CONTENT_EMPTY);
        }
        course.setStatus(1);
        courseMapper.updateById(course);
    }

    /**
     * 教师提交课程审核（管理员可直接发布，不走审核）
     */
    @Transactional
    public void submitForReview(Long id, Long teacherId, boolean admin) {
        CourseInfo course = requireManageable(id, teacherId, admin);
        Integer status = course.getStatus();
        if (Integer.valueOf(1).equals(status) || Integer.valueOf(3).equals(status)) {
            throw new BusinessException(ResultCode.COURSE_STATUS_INVALID);
        }
        Long chapters = chapterMapper.selectCount(new LambdaQueryWrapper<CourseChapter>()
                .eq(CourseChapter::getCourseId, id));
        Long lessons = lessonMapper.selectCount(new LambdaQueryWrapper<CourseLesson>()
                .eq(CourseLesson::getCourseId, id));
        if (chapters == null || chapters == 0 || lessons == null || lessons == 0) {
            throw new BusinessException(ResultCode.CONTENT_EMPTY);
        }
        courseMapper.update(null, new UpdateWrapper<CourseInfo>()
                .eq("id", id)
                .set("status", 3)
                .set("submit_time", LocalDateTime.now())
                .set("review_note", null));
        notificationService.notifyAdmins("COURSE_AUDIT",
                "有新的课程待审核",
                "《" + course.getName() + "》已提交审核，请及时处理。",
                "/admin/courses");
    }

    public void unpublishCourse(Long id, Long teacherId, boolean admin) {
        CourseInfo course = requireManageable(id, teacherId, admin);
        course.setStatus(2);
        courseMapper.updateById(course);
    }

    @Transactional
    public void deleteCourse(Long id, Long teacherId, boolean admin) {
        requireManageable(id, teacherId, admin);
        progressMapper.delete(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getCourseId, id));
        enrollmentMapper.delete(new LambdaQueryWrapper<CourseEnrollment>()
                .eq(CourseEnrollment::getCourseId, id));
        favoriteMapper.delete(new LambdaQueryWrapper<CourseFavorite>()
                .eq(CourseFavorite::getCourseId, id));
        reviewMapper.delete(new LambdaQueryWrapper<CourseReview>()
                .eq(CourseReview::getCourseId, id));
        lessonMapper.delete(new LambdaQueryWrapper<CourseLesson>().eq(CourseLesson::getCourseId, id));
        chapterMapper.delete(new LambdaQueryWrapper<CourseChapter>().eq(CourseChapter::getCourseId, id));
        courseMapper.deleteById(id);
    }

    private CourseInfo requireManageable(Long id, Long userId, boolean admin) {
        CourseInfo course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!admin && !course.getTeacherId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        return course;
    }

    public List<CourseCategory> getCategoryTree() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<CourseCategory>()
                        .eq(CourseCategory::getStatus, 1)
                        .orderByAsc(CourseCategory::getSortOrder)
        );
    }
}
