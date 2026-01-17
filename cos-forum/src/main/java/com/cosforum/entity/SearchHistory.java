package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("search_history")
public class SearchHistory implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 用户ID（可为null，表示匿名搜索）
    private String keyword; // 搜索关键词
    private Integer count; // 搜索次数
    private LocalDateTime lastSearchAt; // 最后搜索时间
    private LocalDateTime createdAt; // 创建时间
}
