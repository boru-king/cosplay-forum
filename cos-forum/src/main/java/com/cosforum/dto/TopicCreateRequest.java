package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TopicCreateRequest {
    @NotBlank(message = "话题名称不能为空")
    @Size(max = 50, message = "话题名称长度不能超过50个字符")
    private String name;

    @NotBlank(message = "所属版块不能为空")
    private String section; // 版块：技巧/妆造/展会/其他

    @Size(max = 200, message = "话题描述长度不能超过200个字符")
    private String description;
}
