package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId; // 作品ID
    private Long userId; // 评论用户ID
    private Long parentId; // 父评论ID（0表示顶级评论）
    private Long rootId; // 根评论ID（顶级评论的id，回复的rootId指向顶级评论）
    private String content; // 评论内容
    private Integer floor; // 楼层号
    private String atUsers; // JSON格式存储@的用户列表
    private Integer status; // 0正常 1隐藏 2删除
    private Integer likeCount; // 点赞数
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
