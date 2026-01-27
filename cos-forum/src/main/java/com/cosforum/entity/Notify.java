package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("notify")
public class Notify implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 接收通知的用户ID
    private String type; // 通知类型：post_audit_pass/post_audit_reject/comment/like/favorite等
    private Long refId; // 关联ID（作品ID、评论ID等）
    private String content; // 通知内容
    private Integer isRead; // 是否已读：0未读 1已读
    private LocalDateTime createdAt;
}
