package com.cosforum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.UserFollow;

import java.util.List;

public interface UserFollowService extends IService<UserFollow> {
    void follow(Long userId, Long targetUserId);
    void unfollow(Long userId, Long targetUserId);
    boolean isFollowing(Long userId, Long targetUserId);
    List<UserResponse> getFollowers(Long userId);
    List<UserResponse> getFollowing(Long userId);
    long getFollowerCount(Long userId);
    long getFollowingCount(Long userId);
}
