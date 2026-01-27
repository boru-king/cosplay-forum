package com.cosforum.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostUpdateRequest {
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    private String cover;
    private String content;

    @Size(max = 9, message = "图片数量不能超过9张")
    private List<String> images;

    private List<String> roleTags;
    private List<String> seriesTags;
    private List<String> styleTags;

    private Boolean watermarkFlag;
    private Integer status;
    private String section; // 展区：技巧/妆造/展会/其他
}

