package com.cosforum.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostQueryRequest {
    private String keyword; // 关键词搜索
    private List<String> roleTags; // 角色标签筛选
    private List<String> seriesTags; // 番剧标签筛选
    private List<String> styleTags; // 风格标签筛选
    private Integer status; // 状态筛选
    private Integer auditStatus; // 审核状态筛选
    private Long authorId; // 作者筛选
    private Long topicId; // 话题筛选
    private String section; // 展区筛选：技巧/妆造/展会/其他
    private String sortBy; // 排序字段：hot/created/like
    private Integer page = 1;
    private Integer pageSize = 20;
}

