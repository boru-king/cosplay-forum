package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AdminService;
import com.cosforum.util.OpLogUtil;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final UserMapper userMapper;
    private final OpLogUtil opLogUtil;

    public AdminController(AdminService adminService, UserMapper userMapper, OpLogUtil opLogUtil) {
        this.adminService = adminService;
        this.userMapper = userMapper;
        this.opLogUtil = opLogUtil;
    }

    /**
     * 审核作品
     */
    @PostMapping("/posts/{postId}/audit")
    public ApiResponse<Void> auditPost(
            @PathVariable Long postId,
            @Valid @RequestBody PostAuditRequest request,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.auditPost(postId, request);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("auditStatus", request.getAuditStatus());
        opLogUtil.log(admin.getId(), "admin:audit_post", detail);
        
        return ApiResponse.success(null);
    }

    /**
     * 获取待审核作品列表
     */
    @GetMapping("/posts/pending")
    public ApiResponse<IPage<PostResponse>> getPendingPosts(
            PostQueryRequest request) {
        IPage<PostResponse> page = adminService.getPendingPosts(request);
        return ApiResponse.success(page);
    }

    /**
     * 删除违规作品
     */
    @DeleteMapping("/posts/{postId}")
    public ApiResponse<Void> deleteViolationPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.deleteViolationPost(postId);
        
        // 记录操作日志
        opLogUtil.log(admin.getId(), "admin:delete_violation_post", "postId", postId);
        
        return ApiResponse.success(null);
    }

    /**
     * 封禁用户
     */
    @PostMapping("/users/{userId}/ban")
    public ApiResponse<Void> banUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.banUser(userId, reason);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("targetUserId", userId);
        detail.put("reason", reason);
        opLogUtil.log(admin.getId(), "admin:ban_user", detail);
        
        return ApiResponse.success(null);
    }

    /**
     * 解封用户
     */
    @PostMapping("/users/{userId}/unban")
    public ApiResponse<Void> unbanUser(
            @PathVariable Long userId,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.unbanUser(userId);
        
        // 记录操作日志
        opLogUtil.log(admin.getId(), "admin:unban_user", "targetUserId", userId);
        
        return ApiResponse.success(null);
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public ApiResponse<StatisticsResponse> getStatistics() {
        StatisticsResponse statistics = adminService.getStatistics();
        return ApiResponse.success(statistics);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
