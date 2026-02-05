package com.cosforum.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportVO {
    private Long id;
    private Long reporterId;
    private String reporterName;
    private String targetType;
    private Long targetId;
    private Long postId; // For COMMENT reports, points to the post it belongs to
    private String targetContent; // Title or short content
    private String fullContent; // Full content for admin view
    private String images; // JSON images for admin view
    private String reason;
    private Integer status;
    private LocalDateTime createdAt;
}
