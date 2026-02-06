package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.AppealRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AppealService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appeals")
public class AppealController {

    private final AppealService appealService;
    private final UserMapper userMapper;

    public AppealController(AppealService appealService, UserMapper userMapper) {
        this.appealService = appealService;
        this.userMapper = userMapper;
    }

    /**
     * 创建申诉
     */
    @PostMapping
    public ApiResponse<Long> createAppeal(
            @Valid @RequestBody AppealRequest request,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        Long appealId = appealService.createAppeal(user.getId(), request);
        return ApiResponse.success(appealId);
    }

    /**
     * 获取我的申诉列表
     */
    @GetMapping("/my")
    public ApiResponse<IPage<AppealResponse>> getMyAppeals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<AppealResponse> appeals = appealService.getMyAppeals(user.getId(), page, pageSize);
        return ApiResponse.success(appeals);
    }

    /**
     * 获取申诉详情
     */
    @GetMapping("/{appealId}")
    public ApiResponse<AppealResponse> getAppealDetail(
            @PathVariable Long appealId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        AppealResponse appeal = appealService.getAppealDetail(appealId, user.getId());
        return ApiResponse.success(appeal);
    }

    /**
     * 获取可申诉的作品列表（被驳回或下架的作品）
     */
    @GetMapping("/appealable-posts")
    public ApiResponse<IPage<com.cosforum.dto.PostResponse>> getAppealablePosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "100") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<com.cosforum.dto.PostResponse> posts = appealService.getAppealablePosts(user.getId(), page, pageSize);
        return ApiResponse.success(posts);
    }

    /**
     * 获取可申诉的评论列表（被删除的评论）
     */
    @GetMapping("/appealable-comments")
    public ApiResponse<IPage<com.cosforum.dto.CommentResponse>> getAppealableComments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "100") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<com.cosforum.dto.CommentResponse> comments = appealService.getAppealableComments(user.getId(), page, pageSize);
        return ApiResponse.success(comments);
    }

    /**
     * 获取我的处罚记录列表（用于申诉）
     */
    @GetMapping("/my-punishes")
    public ApiResponse<IPage<com.cosforum.dto.PunishResponse>> getMyPunishes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "100") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<com.cosforum.dto.PunishResponse> punishes = appealService.getMyPunishes(user.getId(), page, pageSize);
        return ApiResponse.success(punishes);
    }

    /**
     * 创建账号申诉（无需登录）
     */
    @PostMapping("/account")
    public ApiResponse<Long> createAccountAppeal(
            @Valid @RequestBody com.cosforum.dto.AccountAppealRequest request) {
        // 根据用户名或邮箱查找用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getAccount())
                        .or()
                        .eq(User::getEmail, request.getAccount()));
        
        if (user == null) {
            throw new com.cosforum.common.exception.BusinessException(
                    com.cosforum.common.ErrorCode.NOT_FOUND.getCode(), 
                    "未找到该账号，请检查用户名或邮箱是否正确");
        }
        
        // 检查账号是否被封禁
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new com.cosforum.common.exception.BusinessException(
                    com.cosforum.common.ErrorCode.BAD_REQUEST.getCode(), 
                    "该账号未被封禁，无需申诉");
        }
        
        // 创建申诉请求
        com.cosforum.dto.AppealRequest appealRequest = new com.cosforum.dto.AppealRequest();
        appealRequest.setType("account");
        appealRequest.setTargetId(user.getId());
        appealRequest.setContent(request.getContent());
        
        Long appealId = appealService.createAppeal(user.getId(), appealRequest);
        return ApiResponse.success(appealId);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
