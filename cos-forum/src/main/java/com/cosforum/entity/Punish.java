package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("punish")
public class Punish implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 被处罚用户ID
    private String type; // 处罚类型：warn/mute/ban
    private String reason; // 处罚原因
    private Long operatorId; // 操作员ID（管理员）
    private LocalDateTime startAt; // 开始时间
    private LocalDateTime endAt; // 结束时间（null表示永久）
    private LocalDateTime createdAt;
}
