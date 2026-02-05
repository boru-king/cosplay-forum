package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.ReportCreateRequest;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.ReportService;
import com.cosforum.vo.ReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    private final UserMapper userMapper;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> createReport(@RequestBody ReportCreateRequest request, Authentication authentication) {
        User user = getUserFromAuth(authentication);
        reportService.createReport(user.getId(), request);
        return ApiResponse.success(null);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<IPage<ReportVO>> getReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(reportService.getReports(page, pageSize, status));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> processReport(
            @PathVariable Long id,
            @RequestParam Integer action, // 1: Restore, 2: Reject
            @RequestParam(required = false) String remark) {
        reportService.processReport(id, action, remark);
        return ApiResponse.success(null);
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
