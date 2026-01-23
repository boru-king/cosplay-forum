package com.cosforum.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppealHandleRequest {
    @NotNull(message = "处理状态不能为空")
    private Integer status; // 1通过 2驳回
    
    private String handleReason; // 处理原因（可选）
}
