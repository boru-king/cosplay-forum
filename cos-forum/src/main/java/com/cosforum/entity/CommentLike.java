package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("comment_like")
public class CommentLike implements Serializable {
    @TableId(value = "comment_id", type = IdType.INPUT)
    private Long commentId;
    private Long userId;
    private LocalDateTime createdAt;
}
