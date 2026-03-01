package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.PostCreateRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PostUpdateRequest;

public interface PostService {
    Long createPost(Long authorId, PostCreateRequest request);

    void updatePost(Long postId, Long authorId, PostUpdateRequest request);

    /**
     * 重新提交审核（将auditStatus重置为0）
     */
    void resubmitForAudit(Long postId, Long authorId);

    void deletePost(Long postId, Long authorId);

    PostResponse getPostById(Long postId, Long currentUserId);

    /**
     * 查询作品列表（支持高级查询）
     */
    IPage<PostResponse> queryPosts(PostQueryRequest request, Long currentUserId);

    /**
     * 获取可申诉的作品列表（被驳回或下架的作品）
     * @param excludePostIds 需要排除的作品ID列表（如已申诉成功的）
     */
    IPage<PostResponse> getAppealablePosts(Long userId, Integer page, Integer pageSize, java.util.List<Long> excludePostIds);

    void incrementViewCount(Long postId);

    void incrementCommentCount(Long postId);

    void decrementCommentCount(Long postId);

    void calculateHotScore(Long postId);

    IPage<PostResponse> getUserFavorites(Long userId, Integer page, Integer pageSize);

    /**
     * 获取指定收藏夹内的作品
     * @param folderId 收藏夹ID
     * @param page 页码
     * @param pageSize 每页数量
     * @param currentUserId 当前登录用户ID（用于判断是否点赞/收藏状态），可为null
     */
    IPage<PostResponse> getFavoritesByFolder(Long folderId, Integer page, Integer pageSize, Long currentUserId);

    /**
     * 置顶作品（版主/管理员）
     */
    void pinPost(Long postId, Long moderatorId);

    /**
     * 取消置顶作品（版主/管理员）
     */
    void unpinPost(Long postId, Long moderatorId);

    /**
     * 标记作品为精华（版主/管理员）
     */
    void featurePost(Long postId, Long moderatorId);

    /**
     * 取消精华标记（版主/管理员）
     */
    void unfeaturePost(Long postId, Long moderatorId);

    /**
     * 获取置顶作品列表
     */
    IPage<PostResponse> getPinnedPosts(String section, Integer page, Integer pageSize);

    /**
     * 获取精华作品列表
     */
    IPage<PostResponse> getFeaturedPosts(String section, Integer page, Integer pageSize);

    /**
     * 获取用户的草稿
     */
    PostResponse getUserDraft(Long userId);

    /**
     * 保存或更新草稿
     */
    Long saveOrUpdateDraft(Long authorId, PostCreateRequest request);
}

