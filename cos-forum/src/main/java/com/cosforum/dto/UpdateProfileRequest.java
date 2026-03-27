package com.cosforum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {
    @Size(max = 6, message = "昵称长度不能超过6个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]+$", message = "邮箱格式不正确，且不能包含中文等特殊字符")
    private String email;

    @Size(max = 255, message = "个人简介长度不能超过255个字符")
    private String intro;

    private Integer gender; // 0未知 1男 2女

    private LocalDate birthday;

    private String avatar;

    private String tags; // JSON格式的兴趣标签列表

    private String homepageConfig; // JSON格式的个人主页配置（主题、布局等）
}
