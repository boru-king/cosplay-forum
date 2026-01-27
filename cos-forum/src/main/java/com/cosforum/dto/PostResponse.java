package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostResponse {
    private Long id;
    private Long authorId;
    private String authorName;
    private String authorNickname;
    private String authorAvatar;
    private String title;
    private String cover;
    private String content;
    private List<String> images;
    private List<String> roleTags;
    private List<String> seriesTags;
    private List<String> styleTags;
    private Integer watermarkFlag;
    private Integer isPinned; // 是否置顶：0否 1是
    private Integer isFeatured; // 是否精华：0否 1是
    private Integer status;
    private Integer auditStatus;
    private String auditReason;
    private Long viewCount;
    private Long likeCount;
    private Long favCount;
    private Long commentCount;
    private Long hotScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 当前用户是否已点赞/收藏
    private Boolean isLiked;
    private Boolean isFavorited;
}

