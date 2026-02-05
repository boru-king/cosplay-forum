package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotifyResponse {
    private Long id;
    private Long userId;
    private String type;
    private String typeName; // 通知类型名称
    private Long refId;
    private String content;
    private Integer isRead;
    private Integer appealStatus; // 申诉状态：0待处理 1已通过 2已驳回，null表示未申诉
    private LocalDateTime createdAt;
}
