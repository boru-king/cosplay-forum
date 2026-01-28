package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.common.ApiResponse;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.PostCreateRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PostUpdateRequest;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.PostService;
import com.cosforum.service.SearchHistoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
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
            @Valid @RequestBody PostUpdateRequest request,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.updatePost(postId, user.getId(), request);
        return ApiResponse.success(null);
    }

    /**
     * 重新提交审核
     */
    @PostMapping("/{postId}/resubmit")
    public ApiResponse<Void> resubmitForAudit(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.resubmitForAudit(postId, user.getId());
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
        Long currentUserId = null;
        if (authentication != null) {
            try {
                User user = getUserFromAuth(authentication);
                currentUserId = user != null ? user.getId() : null;
            } catch (Exception e) {
                // 如果获取用户失败，继续以游客身份访问
                currentUserId = null;
            }
        }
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
        Long currentUserId = null;
        if (authentication != null) {
            try {
                User user = getUserFromAuth(authentication);
                currentUserId = user != null ? user.getId() : null;
            } catch (Exception e) {
                // 如果获取用户失败，继续以游客身份访问
                currentUserId = null;
            }
        }
        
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

    /**
     * 置顶作品（版主/管理员）
     */
    @PostMapping("/{postId}/pin")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ApiResponse<Void> pinPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.pinPost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 取消置顶作品（版主/管理员）
     */
    @PostMapping("/{postId}/unpin")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ApiResponse<Void> unpinPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.unpinPost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 标记作品为精华（版主/管理员）
     */
    @PostMapping("/{postId}/feature")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ApiResponse<Void> featurePost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.featurePost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 取消精华标记（版主/管理员）
     */
    @PostMapping("/{postId}/unfeature")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ApiResponse<Void> unfeaturePost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.unfeaturePost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 获取置顶作品列表
     */
    @GetMapping("/pinned")
    public ApiResponse<IPage<PostResponse>> getPinnedPosts(
            @RequestParam(required = false) String section,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<PostResponse> posts = postService.getPinnedPosts(section, page, pageSize);
        return ApiResponse.success(posts);
    }

    /**
     * 获取精华作品列表
     */
    @GetMapping("/featured")
    public ApiResponse<IPage<PostResponse>> getFeaturedPosts(
            @RequestParam(required = false) String section,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<PostResponse> posts = postService.getFeaturedPosts(section, page, pageSize);
        return ApiResponse.success(posts);
    }

    /**
     * 获取用户的草稿
     */
    @GetMapping("/draft")
    public ApiResponse<PostResponse> getUserDraft(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        PostResponse draft = postService.getUserDraft(user.getId());
        return ApiResponse.success(draft);
    }

    /**
     * 保存或更新草稿
     */
    @PostMapping("/draft")
    public ApiResponse<Long> saveOrUpdateDraft(
            Authentication authentication,
            @Valid @RequestBody PostCreateRequest request) {
        User user = getUserFromAuth(authentication);
        Long draftId = postService.saveOrUpdateDraft(user.getId(), request);
        return ApiResponse.success(draftId);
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

