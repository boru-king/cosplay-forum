package com.cosforum.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BatchPostAuditRequest {
    @NotEmpty(message = "作品ID列表不能为空")
    private List<Long> postIds;

    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus; // 1通过 2驳回

    private String auditReason; // 驳回原因（可选，驳回时必填）
}
