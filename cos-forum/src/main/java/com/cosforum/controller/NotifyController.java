package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.NotifyResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.NotifyService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifies")
public class NotifyController {

    private final NotifyService notifyService;
    private final UserMapper userMapper;

    public NotifyController(NotifyService notifyService, UserMapper userMapper) {
        this.notifyService = notifyService;
        this.userMapper = userMapper;
    }

    /**
     * 获取我的通知列表
     */
    @GetMapping("/my")
    public ApiResponse<IPage<NotifyResponse>> getMyNotifies(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Boolean unreadOnly,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<NotifyResponse> notifies = notifyService.getMyNotifies(user.getId(), page, pageSize, unreadOnly);
        return ApiResponse.success(notifies);
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        Long count = notifyService.getUnreadCount(user.getId());
        return ApiResponse.success(count);
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{notifyId}/read")
    public ApiResponse<Void> markAsRead(
            @PathVariable Long notifyId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        notifyService.markAsRead(notifyId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        notifyService.markAllAsRead(user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 清空我的所有通知
     */
    @DeleteMapping("/clear")
    public ApiResponse<Void> clearMyNotifies(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        notifyService.clearAll(user.getId());
        return ApiResponse.success(null);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
