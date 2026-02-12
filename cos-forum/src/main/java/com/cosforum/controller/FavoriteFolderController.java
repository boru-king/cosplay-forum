package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.FavoriteFolderCreateRequest;
import com.cosforum.dto.FavoriteFolderResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.FavoriteFolderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites/folders")
public class FavoriteFolderController {

    private final FavoriteFolderService favoriteFolderService;
    private final UserMapper userMapper;

    public FavoriteFolderController(FavoriteFolderService favoriteFolderService, UserMapper userMapper) {
        this.favoriteFolderService = favoriteFolderService;
        this.userMapper = userMapper;
    }

    @PostMapping
    public ApiResponse<Long> createFolder(
            Authentication authentication,
            @Valid @RequestBody FavoriteFolderCreateRequest request) {
        User user = getUserFromAuth(authentication);
        Long folderId = favoriteFolderService.createFolder(user.getId(), request);
        return ApiResponse.success(folderId);
    }

    @DeleteMapping("/{folderId}")
    public ApiResponse<Void> deleteFolder(
            @PathVariable Long folderId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        favoriteFolderService.deleteFolder(folderId, user.getId());
        return ApiResponse.success(null);
    }

    @GetMapping
    public ApiResponse<List<FavoriteFolderResponse>> getUserFolders(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        List<FavoriteFolderResponse> folders = favoriteFolderService.getUserFolders(user.getId());
        return ApiResponse.success(folders);
    }

    @GetMapping("/default")
    public ApiResponse<FavoriteFolderResponse> getDefaultFolder(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        FavoriteFolderResponse folder = favoriteFolderService.getDefaultFolder(user.getId());
        return ApiResponse.success(folder);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<FavoriteFolderResponse>> getUserFoldersByUserId(
            @PathVariable Long userId) {
        List<FavoriteFolderResponse> folders = favoriteFolderService.getUserFolders(userId);
        return ApiResponse.success(folders);
    }

    /**
     * 根据ID获取收藏夹详情
     */
    @GetMapping("/{folderId}")
    public ApiResponse<FavoriteFolderResponse> getFolderById(@PathVariable Long folderId) {
        FavoriteFolderResponse folder = favoriteFolderService.getFolderById(folderId);
        return ApiResponse.success(folder);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
