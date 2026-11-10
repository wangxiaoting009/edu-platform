package com.eduplatform.system.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private SysUserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminUserService adminUserService;

    @Test
    void updateRoleRejectsSelf() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> adminUserService.updateRole(1L, "TEACHER", 1L));

        assertEquals(ResultCode.CANNOT_MODIFY_SELF.getCode(), exception.getCode());
    }

    @Test
    void updateRoleRejectsUnknownRole() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> adminUserService.updateRole(2L, "SUPER", 1L));

        assertEquals(ResultCode.BAD_REQUEST.getCode(), exception.getCode());
    }

    @Test
    void updateRoleChangesUserRole() {
        SysUser user = new SysUser();
        user.setId(2L);
        user.setRole("STUDENT");
        when(userMapper.selectById(2L)).thenReturn(user);

        adminUserService.updateRole(2L, "TEACHER", 1L);

        assertEquals("TEACHER", user.getRole());
        verify(userMapper).updateById(user);
    }

    @Test
    void updateStatusRejectsSelf() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> adminUserService.updateStatus(1L, 0, 1L));

        assertEquals(ResultCode.CANNOT_MODIFY_SELF.getCode(), exception.getCode());
    }

    @Test
    void resetPasswordEncodesAndSaves() {
        SysUser user = new SysUser();
        user.setId(2L);
        when(userMapper.selectById(2L)).thenReturn(user);
        when(passwordEncoder.encode("newpass123")).thenReturn("$2a$encoded");

        adminUserService.resetPassword(2L, "newpass123");

        assertEquals("$2a$encoded", user.getPassword());
        verify(userMapper).updateById(user);
    }
}