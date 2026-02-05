package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("report")
public class Report implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reporterId;
    private String targetType; // POST, COMMENT
    private Long targetId;
    private String reason;
    private Integer status; // 0: PENDING, 1: PROCESSED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
