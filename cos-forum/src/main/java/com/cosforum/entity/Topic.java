package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("topic")
public class Topic implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name; // 话题名称
    private String section; // 版块：技巧/妆造/展会/其他
    private String description; // 话题描述
    private Integer isPinned; // 是否置顶 0否 1是
    private Integer isFeatured; // 是否精华 0否 1是
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
