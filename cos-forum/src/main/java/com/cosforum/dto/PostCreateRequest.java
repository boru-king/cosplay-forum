package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostCreateRequest {
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    private String cover;

    private String content;

    @Size(max = 9, message = "图片数量不能超过9张")
    private List<String> images; // 图片URL列表

    private List<String> roleTags; // 角色标签
    private List<String> seriesTags; // 番剧标签
    private List<String> styleTags; // 风格标签

    private Boolean watermarkFlag; // 是否添加水印

    private Integer status; // 0正常 2草稿

    private String section; // 展区：技巧/妆造/展会/其他
}

