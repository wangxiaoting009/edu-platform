package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.CourseStatVO;
import com.eduplatform.course.dto.InstructorProfileRequest;
import com.eduplatform.course.dto.InstructorVO;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.system.entity.SysTeacher;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysTeacherMapper;
import com.eduplatform.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 讲师主页与讲师资料
 */
@Service
@RequiredArgsConstructor
public class InstructorService {

    private static final int STATUS_PUBLISHED = 1;

    private final SysUserMapper userMapper;
    private final SysTeacherMapper teacherMapper;
    private final CourseInfoMapper courseMapper;
    private final DashboardService dashboardService;

    public InstructorVO getProfile(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        SysTeacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<SysTeacher>()
                .eq(SysTeacher::getUserId, userId));
        List<CourseInfo> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseInfo>()
                .eq(CourseInfo::getTeacherId, userId)
                .eq(CourseInfo::getStatus, STATUS_PUBLISHED)
                .orderByDesc(CourseInfo::getStudentCount));

        InstructorVO vo = new InstructorVO();
        vo.setUserId(userId);
        vo.setNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
        vo.setAvatar(user.getAvatar());
        if (teacher != null) {
            vo.setRealName(teacher.getRealName());
            vo.setTitle(teacher.getTitle());
            vo.setIntroduction(teacher.getIntroduction());
            vo.setAchievements(teacher.getAchievements());
            vo.setFanCount(teacher.getFanCount());
            vo.setRating(teacher.getRating());
        }
        vo.setCourseCount(courses.size());
        List<CourseStatVO> stats = courses.stream().map(dashboardService::toStat).toList();
        vo.setCourses(stats);
        return vo;
    }

    @Transactional
    public void updateProfile(Long userId, InstructorProfileRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname().trim());
        }
        if (StringUtils.hasText(request.getAvatar())) {
            user.setAvatar(request.getAvatar().trim());
        }
        userMapper.updateById(user);

        SysTeacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<SysTeacher>()
                .eq(SysTeacher::getUserId, userId));
        boolean creating = teacher == null;
        if (creating) {
            teacher = new SysTeacher();
            teacher.setUserId(userId);
            teacher.setFanCount(0);
            teacher.setRating(java.math.BigDecimal.valueOf(5.0));
        }
        if (request.getRealName() != null) {
            teacher.setRealName(request.getRealName());
        }
        if (request.getTitle() != null) {
            teacher.setTitle(request.getTitle());
        }
        if (request.getIntroduction() != null) {
            teacher.setIntroduction(request.getIntroduction());
        }
        if (request.getAchievements() != null) {
            teacher.setAchievements(request.getAchievements());
        }
        if (creating) {
            teacherMapper.insert(teacher);
        } else {
            teacherMapper.updateById(teacher);
        }
    }
}