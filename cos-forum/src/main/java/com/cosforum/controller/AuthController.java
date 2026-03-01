package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import com.cosforum.dto.*;
import com.cosforum.service.AuthUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUserService authUserService;
    private final UserMapper userMapper;

    public AuthController(AuthUserService authUserService, UserMapper userMapper) {
        this.authUserService = authUserService;
        this.userMapper = userMapper;
    }

    @PostMapping("/password")
    public ApiResponse<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        String username = authentication.getName();
        authUserService.changePassword(username, request);
        return ApiResponse.success(null);
    }

    @PostMapping("/register")
    public ApiResponse<Long> register(@Valid @RequestBody RegisterRequest request) {
        Long userId = authUserService.register(request);
        return ApiResponse.success(userId);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ip = httpRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = httpRequest.getRemoteAddr();
        }
        String ua = httpRequest.getHeader("User-Agent");
        String token = authUserService.login(request, ip, ua);
        UserProfileResponse profile = authUserService.getProfileByAccount(request.getAccount());
        return ApiResponse.success(LoginResponse.builder().token(token).profile(profile).build());
    }

    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> profile(Authentication authentication) {
        String username = authentication.getName();
        return ApiResponse.success(authUserService.getProfile(username));
    }

    @PutMapping("/profile")
    public ApiResponse<UserProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        String username = authentication.getName();
        return ApiResponse.success(authUserService.updateProfile(username, request));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<UserHomePageResponse> getUserHomePage(@PathVariable Long userId) {
        return ApiResponse.success(authUserService.getUserHomePage(userId));
    }

    @GetMapping("/users/search")
    public ApiResponse<IPage<UserResponse>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        String k = keyword != null ? keyword.trim() : "";
        if (k.isEmpty()) {
            Page<UserResponse> empty = new Page<>(page, pageSize);
            empty.setRecords(java.util.Collections.emptyList());
            empty.setTotal(0);
            return ApiResponse.success(empty);
        }
        Page<User> userPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt)
                .and(w -> w.like(User::getUsername, k)
                        .or().like(User::getNickname, k));
        IPage<User> result = userMapper.selectPage(userPage, wrapper);
        IPage<UserResponse> converted = result.convert(u -> UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nickname(u.getNickname())
                .avatar(u.getAvatar())
                .intro(u.getIntro())
                .build());
        return ApiResponse.success(converted);
    }
}
