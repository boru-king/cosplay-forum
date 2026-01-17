package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试工具控制器
 * 用于生成密码哈希值（仅开发环境使用）
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 生成密码哈希值
     * GET /api/test/password-hash?password=123456
     */
    @GetMapping("/password-hash")
    public ApiResponse<Map<String, Object>> generatePasswordHash(@RequestParam(defaultValue = "123456") String password) {
        String hash = passwordEncoder.encode(password);
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, Object> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("verified", matches);
        result.put("sql", "UPDATE user SET password_hash = '" + hash + "' WHERE username = 'admin';");
        
        return ApiResponse.success(result);
    }

    /**
     * 验证密码哈希值
     * POST /api/test/verify-password
     * Body: {"password": "123456", "hash": "$2a$10$..."}
     */
    @PostMapping("/verify-password")
    public ApiResponse<Map<String, Object>> verifyPassword(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        String hash = request.get("hash");
        
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, Object> result = new HashMap<>();
        result.put("matches", matches);
        result.put("message", matches ? "密码匹配" : "密码不匹配");
        
        return ApiResponse.success(result);
    }
}
