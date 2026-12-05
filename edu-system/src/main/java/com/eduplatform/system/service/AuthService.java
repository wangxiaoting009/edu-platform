package com.eduplatform.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.system.dto.LoginRequest;
import com.eduplatform.system.dto.LoginResponse;
import com.eduplatform.system.dto.RegisterRequest;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import com.eduplatform.system.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    /**
     * 连续失败 5 次锁定 10 分钟
     */
    private static final int MAX_LOGIN_FAIL = 5;
    private static final int LOCK_MINUTES = 10;
    private static final int USER_DISABLED = 0;

    /**
     * 用户不存在时也跑一次 BCrypt 比对，避免通过响应时间枚举用户名。
     * 该哈希仅用于占位，不对应任何有效账号。
     */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$LuGDLXQKcKeYjaQ1cqifguZ6TtnX50JGAheIlNudHUm83OopzjDha";

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        LocalDateTime now = LocalDateTime.now();

        if (user == null) {
            // 不区分“用户不存在”和“密码错误”，并保持与真实校验接近的耗时
            passwordEncoder.matches(request.getPassword(), DUMMY_PASSWORD_HASH);
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(now)) {
            throw new BusinessException(ResultCode.ACCOUNT_LOCKED);
        }
        if (Integer.valueOf(USER_DISABLED).equals(user.getStatus())) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw loginFailure(user, now);
        }

        userMapper.update(null, new UpdateWrapper<SysUser>()
                .eq("id", user.getId())
                .set("login_fail_count", 0)
                .set("lock_until", null)
                .set("last_login_time", now));

        int tokenVersion = user.getTokenVersion() != null ? user.getTokenVersion() : 0;
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), tokenVersion);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole());
        response.setAvatar(user.getAvatar());
        return response;
    }

    private BusinessException loginFailure(SysUser user, LocalDateTime now) {
        int fails = (user.getLoginFailCount() != null ? user.getLoginFailCount() : 0) + 1;
        if (fails >= MAX_LOGIN_FAIL) {
            userMapper.update(null, new UpdateWrapper<SysUser>()
                    .eq("id", user.getId())
                    .set("login_fail_count", fails)
                    .set("lock_until", now.plusMinutes(LOCK_MINUTES)));
            return new BusinessException(ResultCode.ACCOUNT_LOCKED);
        }
        userMapper.update(null, new UpdateWrapper<SysUser>()
                .eq("id", user.getId())
                .set("login_fail_count", fails));
        return new BusinessException(ResultCode.PASSWORD_ERROR);
    }

    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("STUDENT");
        user.setStatus(1);
        userMapper.insert(user);
    }

    /**
     * 退出登录：递增 token 版本，使当前及此前签发的 token 立即失效。
     */
    public void logout(Long userId) {
        if (userId == null) {
            return;
        }
        userMapper.update(null, new UpdateWrapper<SysUser>()
                .eq("id", userId)
                .setSql("token_version = token_version + 1"));
    }
}