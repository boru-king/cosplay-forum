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

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
