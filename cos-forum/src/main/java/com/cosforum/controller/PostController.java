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
        // 1. 先尝试获取当前用户信息（如果是已登录用户）
        Long currentUserId = null;
        if (authentication != null) {
            try {
                User user = getUserFromAuth(authentication);
                currentUserId = user != null ? user.getId() : null;
            } catch (Exception e) {
                // 忽略
            }
        }
        
        // 2. 注意：这里的 getFavoritesByFolder 服务方法原先设计可能是获取"当前用户"在"指定文件夹"的收藏
        // 但如果我们要支持查看"其他用户"的公开收藏夹，这个逻辑需要调整。
        // 原有逻辑：postService.getFavoritesByFolder(user.getId(), folderId, ...) 可能会用 user.getId() 去过滤 favorite_item 表
        // 如果 folderId 属于 User B，但我们传入了 User A 的 ID，查询结果就是空的（因为 User A 没有在这个 folderId 里收藏东西，这个 folderId 是 User B 的）
        
        // 修正逻辑：
        // 我们应该只根据 folderId 查询收藏项，而不应该强制限定 userId 必须是当前登录用户。
        // 当然，如果是私有收藏夹（如果有这个功能），则需要校验权限。目前假设收藏夹都是公开的。
        
        IPage<PostResponse> favorites = postService.getFavoritesByFolder(folderId, page, pageSize, currentUserId);
        return ApiResponse.success(favorites);
    }

    /**
     * 置顶作品（管理员）
     */
    @PostMapping("/{postId}/pin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> pinPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.pinPost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 取消置顶作品（管理员）
     */
    @PostMapping("/{postId}/unpin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> unpinPost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.unpinPost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 标记作品为精华（管理员）
     */
    @PostMapping("/{postId}/feature")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> featurePost(
            @PathVariable Long postId,
            Authentication authentication) {
        User user = getUserFromAuth(authentication);
        postService.featurePost(postId, user.getId());
        return ApiResponse.success(null);
    }

    /**
     * 取消精华标记（管理员）
     */
    @PostMapping("/{postId}/unfeature")
    @PreAuthorize("hasRole('ADMIN')")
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

