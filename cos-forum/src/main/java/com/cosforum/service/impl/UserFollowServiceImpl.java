package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.User;
import com.cosforum.entity.UserFollow;
import com.cosforum.mapper.UserFollowMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.NotifyService;
import com.cosforum.service.UserFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {

    private final UserMapper userMapper;
    private final NotifyService notifyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "不能关注自己");
        }
        
        // 检查目标用户是否存在
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "目标用户不存在");
        }

        // 检查是否已经关注
        if (isFollowing(userId, targetUserId)) {
            return; // 已经关注，直接返回
        }
        
        // 获取关注者信息
        User follower = userMapper.selectById(userId);
        String nickname = follower.getNickname() != null ? follower.getNickname() : follower.getUsername();

        UserFollow follow = new UserFollow();
        follow.setFollowerId(userId);
        follow.setFollowedId(targetUserId);
        follow.setCreatedAt(LocalDateTime.now());
        save(follow);
        
        // 发送通知
        notifyService.sendNotify(targetUserId, "follow", userId, "用户 " + nickname + " 关注了你");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long userId, Long targetUserId) {
        remove(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId)
                .eq(UserFollow::getFollowedId, targetUserId));
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        return count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId)
                .eq(UserFollow::getFollowedId, targetUserId)) > 0;
    }

    @Override
    public List<UserResponse> getFollowers(Long userId) {
        // 查询关注了 userId 的用户列表
        List<UserFollow> follows = list(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowedId, userId));
        
        if (follows.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> followerIds = follows.stream()
                .map(UserFollow::getFollowerId)
                .collect(Collectors.toList());

        List<User> users = userMapper.selectBatchIds(followerIds);
        return users.stream().map(this::convertToUserResponse).collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getFollowing(Long userId) {
        // 查询 userId 关注的用户列表
        List<UserFollow> follows = list(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId));

        if (follows.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> followedIds = follows.stream()
                .map(UserFollow::getFollowedId)
                .collect(Collectors.toList());

        List<User> users = userMapper.selectBatchIds(followedIds);
        return users.stream().map(this::convertToUserResponse).collect(Collectors.toList());
    }

    @Override
    public long getFollowerCount(Long userId) {
        return count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowedId, userId));
    }

    @Override
    public long getFollowingCount(Long userId) {
        return count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId));
    }

    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        BeanUtils.copyProperties(user, response);
        // 这里简化处理，不填充 roles 和 punishes，如果需要可以在这里调用相关 service 获取
        return response;
    }
}
