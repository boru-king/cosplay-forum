package com.cosforum.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private Long postId;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long parentId;
    private Long rootId; // 根评论ID（用于判断是否为第一层回复）
    private String parentUsername; // 父评论用户名（如果是回复）
    private String parentNickname; // 父评论昵称（如果是回复）
    private String content;
    private Integer status;
    private Integer likeCount; // 点赞数
    private Boolean isLiked; // 当前用户是否已点赞
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CommentResponse> replies; // 回复列表（二级评论）
}
