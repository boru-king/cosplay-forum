package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户申诉表
 * 用户可以对处罚（警告、禁言、封号）进行申诉
 */
@Data
@TableName("appeal")
public class Appeal implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 申诉用户ID
    private Long punishId; // 关联的处罚记录ID（可为null，如果是其他类型的申诉）
    private String targetType; // 申诉目标类型：punish/post/comment
    private Long targetId; // 申诉目标ID
    private String type; // 申诉类型：punish/content/account
    private String reason; // 申诉原因
    private String content; // 申诉内容详情
    private Integer status; // 申诉状态：0待处理 1已通过 2已驳回
    private String handleReason; // 处理原因（管理员填写）
    private Long handlerId; // 处理人ID（管理员）
    private LocalDateTime handledAt; // 处理时间
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
