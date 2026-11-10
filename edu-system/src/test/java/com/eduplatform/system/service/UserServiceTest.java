package com.eduplatform.system.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.system.dto.ChangePasswordRequest;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private SysUserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void changePasswordRejectsWrongOldPassword() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setPassword("$2a$old");
        when(userMapper.selectById(1L)).thenReturn(user);
        when(passwordEncoder.matches("wrong", "$2a$old")).thenReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("wrong");
        request.setNewPassword("newpass123");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> userService.changePassword(request, 1L));

        assertEquals(ResultCode.PASSWORD_ERROR.getCode(), exception.getCode());
        verify(userMapper, never()).updateById(user);
    }

    @Test
    void changePasswordEncodesAndSaves() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setPassword("$2a$old");
        when(userMapper.selectById(1L)).thenReturn(user);
        when(passwordEncoder.matches("oldpass", "$2a$old")).thenReturn(true);
        when(passwordEncoder.encode("newpass123")).thenReturn("$2a$new");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass123");

        userService.changePassword(request, 1L);

        assertEquals("$2a$new", user.getPassword());
        verify(userMapper).updateById(user);
    }

    @Test
    void getUserByIdRejectsOtherUsers() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> userService.getUserById(2L, 1L, false));

        assertEquals(ResultCode.NO_PERMISSION.getCode(), exception.getCode());
        verify(userMapper, never()).selectById(2L);
    }
}