package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.AppealHandleRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.dto.OpLogResponse;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.Post;

import java.time.LocalDateTime;

public interface AdminService {
    /**
     * 审核作品
     */
    void auditPost(Long postId, PostAuditRequest request);

    /**
     * 批量审核作品
     */
    void batchAuditPosts(com.cosforum.dto.BatchPostAuditRequest request);

    /**
     * 获取待审核作品列表
     */
    IPage<PostResponse> getPendingPosts(PostQueryRequest request);

    /**
     * 获取已发布作品列表（用于违规下架）
     */
    IPage<PostResponse> getPublishedPosts(PostQueryRequest request);

    /**
     * 下架违规作品（将status设置为1，保持审核状态为通过，可恢复）
     */
    void takeDownPost(Long postId, String reason);

    /**
     * 恢复下架的作品（将status设置为0）
     */
    void restorePost(Long postId);

    /**
     * 删除违规作品（物理删除，不可恢复）
     */
    void deleteViolationPost(Long postId);

    /**
     * 封禁用户
     */
    void banUser(Long userId, String reason, Long operatorId);

    /**
     * 解封用户
     */
    void unbanUser(Long userId, Long operatorId);

    /**
     * 警告用户
     */
    void warnUser(Long userId, String reason, Long operatorId);

    /**
     * 禁言用户
     */
    void muteUser(Long userId, String reason, LocalDateTime endAt, Long operatorId);

    /**
     * 解禁言用户
     */
    void unmuteUser(Long userId);

    /**
     * 获取统计数据
     */
    StatisticsResponse getStatistics();

    /**
     * 获取统计数据（支持筛选）
     */
    StatisticsResponse getStatistics(Integer days, String section);

    /**
     * 获取待处理申诉列表
     */
    IPage<AppealResponse> getPendingAppeals(Integer page, Integer pageSize);

    /**
     * 获取所有申诉列表
     */
    IPage<AppealResponse> getAllAppeals(Integer page, Integer pageSize, Integer status);

    /**
     * 处理申诉
     */
    void handleAppeal(Long appealId, AppealHandleRequest request, Long handlerId);

    /**
     * 获取用户列表（分页）
     */
    IPage<UserResponse> getUserList(Integer page, Integer pageSize, String keyword);

    /**
     * 获取操作日志列表（分页）
     */
    IPage<OpLogResponse> getOpLogs(Integer page, Integer pageSize, Long userId, String action);
}
