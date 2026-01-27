package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppealRequest {
    @NotNull(message = "申诉目标ID不能为空")
    private Long targetId; // 申诉目标ID（处罚记录ID、作品ID、评论ID等）
    
    @NotBlank(message = "申诉目标类型不能为空")
    private String targetType; // 申诉目标类型：punish/post/comment/account
    
    @NotBlank(message = "申诉类型不能为空")
    private String type; // 申诉类型：punish/content/account
    
    private Long punishId; // 关联的处罚记录ID（可选）
    
    private String reason; // 申诉原因
    
    @NotBlank(message = "申诉内容不能为空")
    private String content; // 申诉内容详情
}
