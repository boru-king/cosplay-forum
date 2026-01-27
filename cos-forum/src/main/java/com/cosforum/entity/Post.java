package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("post")
public class Post implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long authorId;
    private String title;
    private String cover;
    private String content;
    private String images; // JSON格式存储图片URL数组
    private String roleTags; // JSON格式
    private String seriesTags; // JSON格式
    private String styleTags; // JSON格式
    private String section; // 展区：技巧/妆造/展会/其他
    private Integer watermarkFlag;
    private Integer isPinned; // 是否置顶：0否 1是
    private Integer isFeatured; // 是否精华：0否 1是
    private Integer status; // 0正常 1下架 2草稿
    private Integer auditStatus; // 0待审 1通过 2驳回
    private String auditReason;
    private Long viewCount;
    private Long likeCount;
    private Long favCount;
    private Long commentCount;
    private Long hotScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
}

