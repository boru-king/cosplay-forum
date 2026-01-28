package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.common.ApiResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.InteractionService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    private final InteractionService interactionService;
    private final UserMapper userMapper;

    public InteractionController(InteractionService interactionService, UserMapper userMapper) {
        this.interactionService = interactionService;
        this.userMapper = userMapper;
    }

    @PostMapping("/posts/{postId}/like")
    public ApiResponse<Void> toggleLike(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        interactionService.toggleLike(postId, user.getId());
        return ApiResponse.success(null);
    }

    @PostMapping("/comments/{commentId}/like")
    public ApiResponse<Void> toggleCommentLike(
            @PathVariable Long commentId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        interactionService.toggleCommentLike(commentId, user.getId());
        return ApiResponse.success(null);
    }

    @PostMapping("/posts/{postId}/favorite")
    public ApiResponse<Void> addFavorite(
            @PathVariable Long postId,
            @RequestParam Long folderId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        interactionService.addFavorite(postId, user.getId(), folderId);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/posts/{postId}/favorite")
    public ApiResponse<Void> removeFavorite(
            @PathVariable Long postId,
            @RequestParam(required = false) Long folderId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        if (folderId != null) {
            // 如果指定了收藏夹，只删除该收藏夹中的收藏
            interactionService.removeFavorite(postId, user.getId(), folderId);
        } else {
            // 如果没有指定收藏夹，删除该用户对该作品的所有收藏
            interactionService.removeAllFavorites(postId, user.getId());
        }
        return ApiResponse.success(null);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
