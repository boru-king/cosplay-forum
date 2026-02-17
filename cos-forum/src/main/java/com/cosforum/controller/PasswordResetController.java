package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import com.cosforum.dto.ResetPasswordRequest;
import com.cosforum.service.AuthUserService;
import com.cosforum.service.VerificationCodeService;
import org.springframework.web.bind.annotation.*;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.common.ErrorCode;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final VerificationCodeService verificationCodeService;
    private final AuthUserService authUserService;

    public PasswordResetController(VerificationCodeService verificationCodeService, AuthUserService authUserService) {
        this.verificationCodeService = verificationCodeService;
        this.authUserService = authUserService;
    }

    @PostMapping("/send-code")
    public ApiResponse<Void> sendCode(@RequestParam String email) {
        verificationCodeService.sendCode(email);
        return ApiResponse.success(null);
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@RequestBody @Validated ResetPasswordRequest request) {
        if (!verificationCodeService.verifyCode(request.getEmail(), request.getCode())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "Invalid or expired verification code");
        }
        
        authUserService.resetPassword(request.getEmail(), request.getNewPassword());
        
        return ApiResponse.success(null);
    }
}
