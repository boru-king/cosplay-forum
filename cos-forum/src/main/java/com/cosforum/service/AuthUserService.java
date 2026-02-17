package com.cosforum.service;

import com.cosforum.dto.ChangePasswordRequest;
import com.cosforum.dto.LoginRequest;
import com.cosforum.dto.RegisterRequest;
import com.cosforum.dto.UpdateProfileRequest;
import com.cosforum.dto.UserHomePageResponse;
import com.cosforum.dto.UserProfileResponse;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface AuthUserService extends UserDetailsService {

    Long register(RegisterRequest request);

    String login(LoginRequest request, String ip, String ua);

    UserProfileResponse getProfile(String username);

    UserProfileResponse getProfileByAccount(String account);

    UserProfileResponse updateProfile(String username, UpdateProfileRequest request);

    void changePassword(String username, ChangePasswordRequest request);

    void resetPassword(String email, String newPassword);

    UserHomePageResponse getUserHomePage(Long userId);
}

