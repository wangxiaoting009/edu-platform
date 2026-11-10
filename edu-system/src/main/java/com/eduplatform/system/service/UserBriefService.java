package com.eduplatform.system.service;

import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 跨模块查询用户简要信息（不暴露密码、邮箱、手机号）
 */
@Service
@RequiredArgsConstructor
public class UserBriefService {

    private final SysUserMapper userMapper;

    public Map<Long, UserBriefVO> getBriefs(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysUser> users = userMapper.selectByIds(userIds);
        return users.stream()
                .map(this::toBrief)
                .collect(Collectors.toMap(UserBriefVO::getId, Function.identity()));
    }

    public UserBriefVO getBrief(Long userId) {
        if (userId == null) {
            return null;
        }
        SysUser user = userMapper.selectById(userId);
        return user != null ? toBrief(user) : null;
    }

    private UserBriefVO toBrief(SysUser user) {
        return new UserBriefVO(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar());
    }
}