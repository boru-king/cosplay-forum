package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.dto.PostCreateRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PostUpdateRequest;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.PostService;
import com.cosforum.service.SearchHistoryService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UserMapper userMapper;
    private final SearchHistoryService searchHistoryService;

    public PostController(PostService postService, UserMapper userMapper, SearchHistoryService searchHistoryService) {
        this.postService = postService;
        this.userMapper = userMapper;
        this.searchHistoryService = searchHistoryService;
    }

    @PostMapping
    public ApiResponse<Long> createPost(
            Authentication authentication,
            @Valid @RequestBody PostCreateRequest request) {
        User user = getUserFromAuth(authentication);
        Long postId = postService.createPost(user.getId(), request);
        return ApiResponse.success(postId);
    }

    @PutMapping("/{postId}")
    public ApiResponse<Void> updatePost(
            @PathVariable Long postId,
            Authentication authentication,
            @Valid @RequestBody PostUpdateRequest request) {
        User user = getUserFromAuth(authentication);
        postService.updatePost(postId, user.getId(), request);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{postId}")
    public ApiResponse<Void> deletePost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.deletePost(postId, user.getId());
        return ApiResponse.success(null);
    }

    @GetMapping("/{postId}")
    public ApiResponse<PostResponse> getPost(
            @PathVariable Long postId,
            Authentication authentication) {
        Long currentUserId = authentication != null ? getUserFromAuth(authentication).getId() : null;
        PostResponse post = postService.getPostById(postId, currentUserId);
        // 增加浏览量
        if (currentUserId == null || !post.getAuthorId().equals(currentUserId)) {
            postService.incrementViewCount(postId);
        }
        return ApiResponse.success(post);
    }

    @GetMapping
    public ApiResponse<IPage<PostResponse>> queryPosts(
            PostQueryRequest request,
            Authentication authentication) {
        Long currentUserId = authentication != null ? getUserFromAuth(authentication).getId() : null;
        
        // 记录搜索历史（如果有关键词）
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            searchHistoryService.recordSearch(currentUserId, request.getKeyword());
        }
        
        IPage<PostResponse> page = postService.queryPosts(request, currentUserId);
        return ApiResponse.success(page);
    }

    @GetMapping("/favorites")
    public ApiResponse<IPage<PostResponse>> getUserFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<PostResponse> favorites = postService.getUserFavorites(user.getId(), page, pageSize);
        return ApiResponse.success(favorites);
    }

    @GetMapping("/favorites/folder/{folderId}")
    public ApiResponse<IPage<PostResponse>> getFavoritesByFolder(
            @PathVariable Long folderId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        IPage<PostResponse> favorites = postService.getFavoritesByFolder(user.getId(), folderId, page, pageSize);
        return ApiResponse.success(favorites);
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username));
    }
}

