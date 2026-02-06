package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.AppealRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PunishResponse;

public interface AppealService {
    /**
     * 创建申诉
     */
    Long createAppeal(Long userId, AppealRequest request);

    /**
     * 获取我的申诉列表
     */
    IPage<AppealResponse> getMyAppeals(Long userId, Integer page, Integer pageSize);

    /**
     * 获取申诉详情
     */
    AppealResponse getAppealDetail(Long appealId, Long userId);

    /**
     * 获取用户的可申诉作品列表（被驳回或下架的作品）
     */
    IPage<PostResponse> getAppealablePosts(Long userId, Integer page, Integer pageSize);

    /**
     * 获取用户的可申诉评论列表（被删除的评论）
     */
    IPage<com.cosforum.dto.CommentResponse> getAppealableComments(Long userId, Integer page, Integer pageSize);

    /**
     * 获取用户的处罚记录列表（用于申诉）
     */
    IPage<PunishResponse> getMyPunishes(Long userId, Integer page, Integer pageSize);
}
