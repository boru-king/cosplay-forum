package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("topic_post")
public class TopicPost implements Serializable {
    @TableId(value = "topic_id", type = IdType.INPUT)
    private Long topicId;
    private Long postId;
    private LocalDateTime createdAt;
}
