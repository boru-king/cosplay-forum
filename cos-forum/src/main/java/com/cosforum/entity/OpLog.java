package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("op_log")
public class OpLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 操作用户ID（可为null）
    private String action; // 操作类型
    private String ip; // IP地址
    private String ua; // User-Agent
    private String detail; // JSON格式存储操作详情
    private LocalDateTime createdAt;
}
