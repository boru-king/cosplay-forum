package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("favorite_item")
public class FavoriteItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 复合唯一键 (folder_id, post_id) 在数据库层面约束 */
    private Long folderId;
    private Long userId;
    private Long postId;
    private LocalDateTime createdAt;
}

