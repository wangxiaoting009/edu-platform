package com.eduplatform.system.security;

import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 校验 JWT，并结合数据库中的用户状态与 token 版本号：
 * 账号被禁用、修改密码/角色、主动退出后，旧 token 立即失效。
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final int USER_ENABLED = 1;

    private final JwtUtil jwtUtil;
    private final SysUserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getTokenFromRequest(request);
        Claims claims = StringUtils.hasText(token) ? jwtUtil.parseTokenOrNull(token) : null;

        if (claims != null) {
            Long userId = claims.get("userId", Long.class);
            SysUser user = userId != null ? userMapper.selectById(userId) : null;

            if (user != null && Integer.valueOf(USER_ENABLED).equals(user.getStatus())) {
                int currentVersion = user.getTokenVersion() != null ? user.getTokenVersion() : 0;
                Integer tokenVersion = claims.get("ver", Integer.class);

                if (tokenVersion != null && tokenVersion == currentVersion) {
                    List<SimpleGrantedAuthority> authorities = List.of(
                            new SimpleGrantedAuthority("ROLE_" + user.getRole())
                    );
                    LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(loginUser, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}