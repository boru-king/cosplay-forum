package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.AppealHandleRequest;
import com.cosforum.dto.AppealResponse;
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

    @org.springframework.beans.factory.annotation.Autowired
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
     * 批量审核作品
     */
    @PostMapping("/posts/batch-audit")
    public ApiResponse<Void> batchAuditPosts(
            @Valid @RequestBody com.cosforum.dto.BatchPostAuditRequest request,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.batchAuditPosts(request);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postIds", request.getPostIds());
        detail.put("count", request.getPostIds().size());
        detail.put("auditStatus", request.getAuditStatus());
        opLogUtil.log(admin.getId(), "admin:batch_audit_posts", detail);
        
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
     * 获取已发布作品列表（用于违规下架）
     */
    @GetMapping("/posts/published")
    public ApiResponse<IPage<PostResponse>> getPublishedPosts(
            PostQueryRequest request) {
        IPage<PostResponse> page = adminService.getPublishedPosts(request);
        return ApiResponse.success(page);
    }

    /**
     * 下架违规作品
     */
    @PostMapping("/posts/{postId}/take-down")
    public ApiResponse<Void> takeDownPost(
            @PathVariable Long postId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.takeDownPost(postId, reason);
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 恢复下架的作品
     */
    @PostMapping("/posts/{postId}/restore")
    public ApiResponse<Void> restorePost(
            @PathVariable Long postId,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.restorePost(postId);
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 删除违规作品（物理删除）
     */
    @DeleteMapping("/posts/{postId}")
    public ApiResponse<Void> deleteViolationPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.deleteViolationPost(postId);
        
        // 记录操作日志已在service中完成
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
        adminService.banUser(userId, reason, admin.getId());
        
        // 记录操作日志已在service中完成（包括通知）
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
        adminService.unbanUser(userId, admin.getId());
        
        // 记录操作日志
        opLogUtil.log(admin.getId(), "admin:unban_user", "targetUserId", userId);
        
        return ApiResponse.success(null);
    }

    /**
     * 警告用户
     */
    @PostMapping("/users/{userId}/warn")
    public ApiResponse<Void> warnUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.warnUser(userId, reason, admin.getId());
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 禁言用户
     */
    @PostMapping("/users/{userId}/mute")
    public ApiResponse<Void> muteUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) Integer days, // 禁言天数，null表示永久
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        
        java.time.LocalDateTime endAt = null;
        if (days != null && days > 0) {
            endAt = java.time.LocalDateTime.now().plusDays(days);
        }
        
        adminService.muteUser(userId, reason, endAt, admin.getId());
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 解禁言用户
     */
    @PostMapping("/users/{userId}/unmute")
    public ApiResponse<Void> unmuteUser(
            @PathVariable Long userId,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.unmuteUser(userId);
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public ApiResponse<StatisticsResponse> getStatistics(
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String section) {
        StatisticsResponse statistics = adminService.getStatistics(days, section);
        return ApiResponse.success(statistics);
    }

    /**
     * 获取待处理申诉列表
     */
    @GetMapping("/appeals/pending")
    public ApiResponse<IPage<AppealResponse>> getPendingAppeals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<AppealResponse> appeals = adminService.getPendingAppeals(page, pageSize);
        return ApiResponse.success(appeals);
    }

    /**
     * 获取所有申诉列表
     */
    @GetMapping("/appeals")
    public ApiResponse<IPage<AppealResponse>> getAllAppeals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        IPage<AppealResponse> appeals = adminService.getAllAppeals(page, pageSize, status);
        return ApiResponse.success(appeals);
    }

    /**
     * 处理申诉
     */
    @PostMapping("/appeals/{appealId}/handle")
    public ApiResponse<Void> handleAppeal(
            @PathVariable Long appealId,
            @Valid @RequestBody AppealHandleRequest request,
            Authentication authentication) {
        User admin = getUserFromAuth(authentication);
        adminService.handleAppeal(appealId, request, admin.getId());
        
        // 记录操作日志已在service中完成
        return ApiResponse.success(null);
    }

    /**
     * 获取用户列表
     */
    @GetMapping("/users")
    public ApiResponse<IPage<com.cosforum.dto.UserResponse>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        IPage<com.cosforum.dto.UserResponse> users = adminService.getUserList(page, pageSize, keyword);
        return ApiResponse.success(users);
    }

    /**
     * 获取操作日志列表
     */
    @GetMapping("/logs")
    public ApiResponse<IPage<com.cosforum.dto.OpLogResponse>> getOpLogs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action) {
        IPage<com.cosforum.dto.OpLogResponse> logs = adminService.getOpLogs(page, pageSize, userId, action);
        return ApiResponse.success(logs);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
