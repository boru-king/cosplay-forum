package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sensitive_word")
public class SensitiveWord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String word; // 敏感词
    private Integer level; // 敏感级别 1低 2中 3高
    private Long hitCount; // 命中次数
    private LocalDateTime createdAt;
}
