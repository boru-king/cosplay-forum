package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.NotifyResponse;

public interface NotifyService {
    /**
     * 发送通知
     */
    void sendNotify(Long userId, String type, Long refId, String content);

    /**
     * 获取我的通知列表
     */
    IPage<NotifyResponse> getMyNotifies(Long userId, Integer page, Integer pageSize, Boolean unreadOnly);

    /**
     * 标记通知为已读
     */
    void markAsRead(Long notifyId, Long userId);

    /**
     * 标记所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 清空用户的所有通知
     */
    void clearAll(Long userId);

    /**
     * 获取未读通知数量
     */
    Long getUnreadCount(Long userId);
}
