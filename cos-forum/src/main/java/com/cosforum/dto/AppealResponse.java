package com.cosforum.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AppealResponse {
    private Long id;
    private Long userId;
    private String username; // 申诉用户名称
    private String nickname; // 申诉用户昵称
    private Long punishId; // 关联的处罚记录ID
    private String targetType; // 申诉目标类型
    private Long targetId; // 申诉目标ID
    private String type; // 申诉类型
    private String reason; // 申诉原因
    private String content; // 申诉内容详情
    private Integer status; // 申诉状态：0待处理 1已通过 2已驳回
    private String handleReason; // 处理原因
    private Long handlerId; // 处理人ID
    private String handlerName; // 处理人名称
    private LocalDateTime handledAt; // 处理时间
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
