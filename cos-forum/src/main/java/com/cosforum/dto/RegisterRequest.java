package com.cosforum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "username is required")
    @Size(min = 4, max = 10, message = "username length 4-10")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含英文字母、数字和下划线")
    private String username;

    @Email(message = "email format invalid")
    @NotBlank(message = "email is required")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]+$", message = "邮箱格式不正确，且不能包含中文等特殊字符")
    private String email;

    @NotBlank(message = "password is required")
    @Size(min = 6, max = 16, message = "password length 6-16")
    private String password;

    private String nickname;
}

