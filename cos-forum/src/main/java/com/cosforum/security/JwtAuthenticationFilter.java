package com.cosforum.security;

import com.cosforum.service.AuthUserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final AuthUserService authUserService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, AuthUserService authUserService) {
        this.jwtUtil = jwtUtil;
        this.authUserService = authUserService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = jwtUtil.parseToken(token);
                if (!jwtUtil.isExpired(claims) && SecurityContextHolder.getContext().getAuthentication() == null) {
                    String username = claims.getSubject();
                    UserDetails userDetails = authUserService.loadUserByUsername(username);
                    
                    // 核心修复：实时校验用户账号状态（封禁/禁用）
                    // userDetails.isEnabled() 会返回 false 如果用户状态不是 0
                    if (!userDetails.isEnabled()) {
                        logger.warn("用户已被封禁或禁用，拒绝访问: {}", username);
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":40301,\"message\":\"您的账号已被封禁或禁用，请联系管理员\"}");
                        return;
                    }
                    
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.debug("JWT认证成功: {}", username);
                } else if (jwtUtil.isExpired(claims)) {
                    logger.warn("JWT token已过期: {}", request.getRequestURI());
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
                    return;
                }
            } catch (Exception e) {
                logger.warn("JWT token解析失败: {}, URI: {}", e.getMessage(), request.getRequestURI());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"登录状态无效或已过期，请重新登录\"}");
                return;
            }
        } else {
            String requestURI = request.getRequestURI();
            if (requestURI.startsWith("/api/posts") && !"GET".equals(request.getMethod())) {
                logger.debug("POST/PUT/DELETE请求未携带JWT token: {}", requestURI);
            }
        }
        filterChain.doFilter(request, response);
    }
}

