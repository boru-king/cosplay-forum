package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FavoriteFolderCreateRequest {
    @NotBlank(message = "收藏夹名称不能为空")
    @Size(max = 100, message = "收藏夹名称长度不能超过100个字符")
    private String name;

    @Size(max = 255, message = "描述长度不能超过255个字符")
    private String description;
}
