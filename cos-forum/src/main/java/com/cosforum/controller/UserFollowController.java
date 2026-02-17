package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.common.ApiResponse;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.UserFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follows")
@RequiredArgsConstructor
public class UserFollowController {

    private final UserFollowService userFollowService;
    private final UserMapper userMapper;

    @PostMapping("/{targetUserId}")
    public ApiResponse<Void> follow(
            @PathVariable Long targetUserId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        userFollowService.follow(user.getId(), targetUserId);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{targetUserId}")
    public ApiResponse<Void> unfollow(
            @PathVariable Long targetUserId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        userFollowService.unfollow(user.getId(), targetUserId);
        return ApiResponse.success(null);
    }

    @GetMapping("/is-following/{targetUserId}")
    public ApiResponse<Boolean> isFollowing(
            @PathVariable Long targetUserId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        boolean isFollowing = userFollowService.isFollowing(user.getId(), targetUserId);
        return ApiResponse.success(isFollowing);
    }

    @GetMapping("/followers/{userId}")
    public ApiResponse<List<UserResponse>> getFollowers(@PathVariable Long userId) {
        List<UserResponse> followers = userFollowService.getFollowers(userId);
        return ApiResponse.success(followers);
    }

    @GetMapping("/following/{userId}")
    public ApiResponse<List<UserResponse>> getFollowing(@PathVariable Long userId) {
        List<UserResponse> following = userFollowService.getFollowing(userId);
        return ApiResponse.success(following);
    }

    @GetMapping("/stats/{userId}")
    public ApiResponse<Map<String, Long>> getFollowStats(@PathVariable Long userId) {
        long followerCount = userFollowService.getFollowerCount(userId);
        long followingCount = userFollowService.getFollowingCount(userId);
        return ApiResponse.success(Map.of(
                "followerCount", followerCount,
                "followingCount", followingCount
        ));
    }

    private User getUserFromAuth(Authentication authentication) {
        if (authentication == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
