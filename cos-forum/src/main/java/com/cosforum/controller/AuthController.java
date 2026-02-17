package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import com.cosforum.dto.*;
import com.cosforum.service.AuthUserService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUserService authUserService;

    public AuthController(AuthUserService authUserService) {
        this.authUserService = authUserService;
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
}
