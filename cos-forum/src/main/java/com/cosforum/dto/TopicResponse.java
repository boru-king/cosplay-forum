package com.cosforum.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TopicResponse {
    private Long id;
    private String name;
    private String section;
    private String description;
    private Boolean isPinned;
    private Boolean isFeatured;
    private Integer postCount; // 话题下的作品数
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
