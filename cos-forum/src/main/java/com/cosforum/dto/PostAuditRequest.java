package com.cosforum.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostAuditRequest {
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus; // 1通过 2驳回

    private String auditReason; // 驳回原因（可选）
}
