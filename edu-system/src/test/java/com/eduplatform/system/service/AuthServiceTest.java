package com.eduplatform.system.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.system.dto.LoginRequest;
import com.eduplatform.system.dto.LoginResponse;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import com.eduplatform.system.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private SysUserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void fifthFailureLocksAccount() {
        SysUser user = user(4, null);
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("bad", "hash")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(request("bad")));

        assertEquals(ResultCode.ACCOUNT_LOCKED.getCode(), exception.getCode());
        verify(userMapper).update(isNull(), any());
    }

    @Test
    void lockedAccountRejectsEvenCorrectPassword() {
        SysUser user = user(5, LocalDateTime.now().plusMinutes(10));
        when(userMapper.selectOne(any())).thenReturn(user);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(request("right")));

        assertEquals(ResultCode.ACCOUNT_LOCKED.getCode(), exception.getCode());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void unknownUserReturnsPasswordError() {
        when(userMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(request("whatever")));

        assertEquals(ResultCode.PASSWORD_ERROR.getCode(), exception.getCode());
        verify(passwordEncoder).matches("whatever", "$2a$10$LuGDLXQKcKeYjaQ1cqifguZ6TtnX50JGAheIlNudHUm83OopzjDha");
    }

    @Test
    void loginSuccessResetsFailuresAndIssuesVersionedToken() {
        SysUser user = user(2, null);
        user.setTokenVersion(3);
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("right", "hash")).thenReturn(true);
        when(jwtUtil.generateToken(1L, "alice", "STUDENT", 3)).thenReturn("token");

        LoginResponse response = authService.login(request("right"));

        assertEquals("token", response.getToken());
        assertEquals("alice", response.getUsername());
        verify(userMapper).update(isNull(), any());
    }

    @Test
    void logoutIncrementsTokenVersion() {
        authService.logout(1L);

        verify(userMapper).update(isNull(), any());
    }

    private LoginRequest request(String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername("alice");
        request.setPassword(password);
        return request;
    }

    private SysUser user(int failCount, LocalDateTime lockUntil) {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword("hash");
        user.setRole("STUDENT");
        user.setStatus(1);
        user.setLoginFailCount(failCount);
        user.setLockUntil(lockUntil);
        user.setTokenVersion(0);
        return user;
    }
}