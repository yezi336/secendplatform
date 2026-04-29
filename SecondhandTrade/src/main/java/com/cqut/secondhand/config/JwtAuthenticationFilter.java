package com.cqut.secondhand.config;

import com.cqut.secondhand.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 每个请求执行一次：从 Authorization Bearer 解析 JWT，写入 Spring Security 上下文。
 * 统一处理登录校验
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 获取请求头中的token
        String authHeader = request.getHeader(jwtUtil.getHeader());

        if (authHeader != null && authHeader.startsWith(jwtUtil.getTokenPrefix())) {
            String authToken = authHeader.substring(jwtUtil.getTokenPrefix().length()).trim();

            try {
                // 验证token
                Claims claims = jwtUtil.getClaimsFromToken(authToken);

                if (claims != null && !jwtUtil.isTokenExpired(authToken)) {
                    String username = claims.get("username", String.class);
                    Object userIdObj = claims.get("userId");
                    Long userId = userIdObj != null ? ((Number) userIdObj).longValue() : null;
                    Object userTypeObj = claims.get("userType");
                    Integer userType = userTypeObj != null ? ((Number) userTypeObj).intValue() : null;

                    // 供 Controller 获取当前登录用户 ID
                    if (userId != null) {
                        request.setAttribute("userId", userId);
                    }
                    if (userType != null) {
                        request.setAttribute("userType", userType);
                    }

                    // 设置认证信息
                    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        null
                                );
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                // token验证失败，继续过滤器链
                logger.error("JWT token验证失败: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}