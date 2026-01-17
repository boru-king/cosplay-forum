package com.cosforum.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希生成工具
 * 用于生成测试数据的密码哈希值
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        String hash = encoder.encode(password);
        System.out.println("=========================================");
        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash: " + hash);
        System.out.println("=========================================");
        
        // 验证
        boolean matches = encoder.matches(password, hash);
        System.out.println("Verification: " + matches);
        System.out.println("=========================================");
        
        // 生成多个哈希值（BCrypt每次生成都不同，但都能验证）
        System.out.println("\n生成5个不同的哈希值（都可以验证密码123456）:");
        for (int i = 0; i < 5; i++) {
            String newHash = encoder.encode(password);
            boolean verified = encoder.matches(password, newHash);
            System.out.println((i + 1) + ". " + newHash + " -> " + verified);
        }
    }
}
