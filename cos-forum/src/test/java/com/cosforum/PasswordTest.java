package com.cosforum;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    
    @Test
    public void testPasswordHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        
        // 测试现有的哈希值
        String existingHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        boolean matches1 = encoder.matches(password, existingHash);
        System.out.println("现有哈希值验证: " + matches1);
        
        // 生成新的哈希值
        String newHash = encoder.encode(password);
        System.out.println("新生成的哈希值: " + newHash);
        
        // 验证新哈希值
        boolean matches2 = encoder.matches(password, newHash);
        System.out.println("新哈希值验证: " + matches2);
        
        // 生成多个哈希值供选择
        System.out.println("\n=== 可用的哈希值（都可以验证密码123456）===");
        for (int i = 0; i < 3; i++) {
            String hash = encoder.encode(password);
            boolean verified = encoder.matches(password, hash);
            System.out.println((i + 1) + ". " + hash + " -> " + verified);
        }
    }
}
