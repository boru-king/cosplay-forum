package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserHomePageResponse {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String intro;
    private Integer gender;
    private LocalDate birthday;
    private String email; // 邮箱（仅自己可见或根据隐私设置）
    private String tags;
    private LocalDateTime createdAt;
    
    // 统计信息
    private Long postCount;      // 发布作品数
    private Long likeCount;      // 获得点赞数
    private Long favoriteCount;  // 收藏数
    private Long followerCount; // 粉丝数（如果后续需要）
    
    // 个人主页配置
    private String homepageConfig; // JSON格式的个人主页配置
}

