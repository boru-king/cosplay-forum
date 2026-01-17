package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("post_like")
public class PostLike implements Serializable {
    @TableId(value = "post_id", type = IdType.INPUT)
    private Long postId;
    private Long userId;
    private LocalDateTime createdAt;
}

