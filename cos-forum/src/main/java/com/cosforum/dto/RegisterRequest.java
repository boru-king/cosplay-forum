package com.cosforum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "username is required")
    @Size(min = 4, max = 32, message = "username length 4-32")
    private String username;

    @Email(message = "email format invalid")
    @NotBlank(message = "email is required")
    private String email;

    @NotBlank(message = "password is required")
    @Size(min = 6, max = 16, message = "password length 6-16")
    private String password;

    private String nickname;
}

