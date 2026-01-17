package com.cosforum.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FavoriteFolderResponse {
    private Long id;
    private Long userId;
    private String name;
    private String description;
    private Boolean isDefault;
    private Integer itemCount; // 收藏的作品数量
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
