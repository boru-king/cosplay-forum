package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.CommentCreateRequest;
import com.cosforum.dto.CommentResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;
    private final UserMapper userMapper;

    public CommentController(CommentService commentService, UserMapper userMapper) {
        this.commentService = commentService;
        this.userMapper = userMapper;
    }

    @PostMapping
    public ApiResponse<Long> createComment(
            Authentication authentication,
            @Valid @RequestBody CommentCreateRequest request) {
        User user = getUserFromAuth(authentication);
        Long commentId = commentService.createComment(user.getId(), request);
        return ApiResponse.success(commentId);
    }

    @DeleteMapping("/{commentId}")
    public ApiResponse<Void> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        commentService.deleteComment(commentId, user.getId());
        return ApiResponse.success(null);
    }

    @GetMapping("/post/{postId}")
    public ApiResponse<IPage<CommentResponse>> getCommentsByPostId(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        Long currentUserId = null;
        if (authentication != null) {
            try {
                User user = getUserFromAuth(authentication);
                currentUserId = user != null ? user.getId() : null;
            } catch (Exception e) {
                // 忽略认证错误，允许未登录用户查看评论
            }
        }
        IPage<CommentResponse> comments = commentService.getCommentsByPostId(postId, page, pageSize, currentUserId);
        return ApiResponse.success(comments);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}
