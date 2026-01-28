package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AccountAppealRequest {
    @NotBlank(message = "用户名或邮箱不能为空")
    private String account; // 用户名或邮箱
    
    @NotBlank(message = "申诉原因不能为空")
    private String reason; // 申诉原因
    
    @NotBlank(message = "申诉内容不能为空")
    private String content; // 申诉内容详情
}
