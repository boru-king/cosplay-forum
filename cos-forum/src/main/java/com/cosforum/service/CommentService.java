package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.CommentCreateRequest;
import com.cosforum.dto.CommentResponse;

public interface CommentService {
    /**
     * 创建评论
     */
    Long createComment(Long userId, CommentCreateRequest request);

    /**
     * 删除评论
     */
    void deleteComment(Long commentId, Long userId);

    /**
     * 获取作品的评论列表（分页）
     * @param currentUserId 当前用户ID，用于判断是否已点赞，可为null
     */
    IPage<CommentResponse> getCommentsByPostId(Long postId, Integer page, Integer pageSize, Long currentUserId);

    /**
     * 获取评论数量
     */
    Long getCommentCountByPostId(Long postId);
}
