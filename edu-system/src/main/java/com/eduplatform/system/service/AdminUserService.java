package com.eduplatform.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.system.dto.AdminUserVO;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端：用户与角色管理
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final Set<String> ALLOWED_ROLES = Set.of("STUDENT", "TEACHER", "ADMIN");

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public Page<AdminUserVO> list(int page, int size, String keyword, String role, Integer status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query.like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getNickname, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> userPage = userMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        Page<AdminUserVO> result = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<AdminUserVO> records = userPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        result.setRecords(records);
        return result;
    }

    @Transactional
    public void updateRole(Long userId, String role, Long currentUserId) {
        if (!ALLOWED_ROLES.contains(role)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "角色不合法");
        }
        if (userId.equals(currentUserId)) {
            throw new BusinessException(ResultCode.CANNOT_MODIFY_SELF);
        }
        SysUser user = requireUser(userId);
        user.setRole(role);
        bumpTokenVersion(user);
        userMapper.updateById(user);
    }

    @Transactional
    public void updateStatus(Long userId, Integer status, Long currentUserId) {
        if (userId.equals(currentUserId)) {
            throw new BusinessException(ResultCode.CANNOT_MODIFY_SELF);
        }
        SysUser user = requireUser(userId);
        user.setStatus(status);
        bumpTokenVersion(user);
        userMapper.updateById(user);
    }

    @Transactional
    public void resetPassword(Long userId, String rawPassword) {
        SysUser user = requireUser(userId);
        user.setPassword(passwordEncoder.encode(rawPassword));
        bumpTokenVersion(user);
        userMapper.updateById(user);
    }

    /**
     * 角色/状态/密码变更后递增 token 版本，旧 token 立即失效。
     */
    private void bumpTokenVersion(SysUser user) {
        user.setTokenVersion((user.getTokenVersion() != null ? user.getTokenVersion() : 0) + 1);
    }

    private SysUser requireUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    private AdminUserVO toVO(SysUser user) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}