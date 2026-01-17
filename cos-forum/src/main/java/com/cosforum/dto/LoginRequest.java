package com.cosforum.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "username or email is required")
    private String account;

    @NotBlank(message = "password is required")
    private String password;
}

