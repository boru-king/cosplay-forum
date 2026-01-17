package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.common.ApiResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.SearchHistoryService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;
    private final UserMapper userMapper;

    public SearchHistoryController(SearchHistoryService searchHistoryService, UserMapper userMapper) {
        this.searchHistoryService = searchHistoryService;
        this.userMapper = userMapper;
    }

    /**
     * 获取用户的搜索历史
     */
    @GetMapping("/history")
    public ApiResponse<List<String>> getUserSearchHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "10") Integer limit) {
        Long userId = authentication != null ? getUserFromAuth(authentication).getId() : null;
        List<String> history = searchHistoryService.getUserSearchHistory(userId, limit);
        return ApiResponse.success(history);
    }

    /**
     * 获取热门搜索关键词
     */
    @GetMapping("/hot")
    public ApiResponse<List<String>> getHotSearchKeywords(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<String> hotKeywords = searchHistoryService.getHotSearchKeywords(limit);
        return ApiResponse.success(hotKeywords);
    }

    /**
     * 清除用户的搜索历史
     */
    @DeleteMapping("/history")
    public ApiResponse<Void> clearUserSearchHistory(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        searchHistoryService.clearUserSearchHistory(user.getId());
        return ApiResponse.success(null);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
