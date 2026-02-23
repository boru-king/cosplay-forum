package com.cosforum.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostQueryRequest {
    private String keyword; // 关键词搜索
    private List<String> tags; // 标签筛选
    private Integer status; // 状态筛选
    private Integer auditStatus; // 审核状态筛选
    private Long authorId; // 作者筛选
    private Long topicId; // 话题筛选
    private String section; // 展区筛选：技巧/妆造/展会/其他
    private String sortBy; // 排序字段：hot/created/like
    private Boolean onlyFollowed; // 只看关注
    private Boolean excludePinned; // 是否排除置顶作品
    private Integer page = 1;
    private Integer pageSize = 20;
}

