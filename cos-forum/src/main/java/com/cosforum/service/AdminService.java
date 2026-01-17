package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.entity.Post;

public interface AdminService {
    /**
     * 审核作品
     */
    void auditPost(Long postId, PostAuditRequest request);

    /**
     * 获取待审核作品列表
     */
    IPage<PostResponse> getPendingPosts(PostQueryRequest request);

    /**
     * 删除违规作品（管理员删除）
     */
    void deleteViolationPost(Long postId);

    /**
     * 封禁用户
     */
    void banUser(Long userId, String reason);

    /**
     * 解封用户
     */
    void unbanUser(Long userId);

    /**
     * 获取统计数据
     */
    StatisticsResponse getStatistics();
}
