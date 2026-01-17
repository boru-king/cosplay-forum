package com.cosforum.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatisticsResponse {
    // 用户统计
    private Long totalUsers;
    private Long activeUsers; // 最近30天活跃用户
    private Long newUsersToday; // 今日新增用户
    
    // 作品统计
    private Long totalPosts;
    private Long publishedPosts; // 已发布作品
    private Long pendingPosts; // 待审核作品
    private Long rejectedPosts; // 已驳回作品
    
    // 互动统计
    private Long totalLikes;
    private Long totalFavorites;
    private Long totalComments;
    private Long totalViews;
}
