package com.cosforum.service.impl;

import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.service.EmailService;
import com.cosforum.service.VerificationCodeService;
import com.cosforum.service.AuthUserService;
import com.cosforum.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.mapper.UserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Random;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;
    private final UserMapper userMapper;

    public VerificationCodeServiceImpl(StringRedisTemplate redisTemplate, EmailService emailService, UserMapper userMapper) {
        this.redisTemplate = redisTemplate;
        this.emailService = emailService;
        this.userMapper = userMapper;
    }

    @Override
    public void sendCode(String email) {
        // Check if email exists
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (count == 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        // Generate 6-digit code
        String code = String.valueOf(new Random().nextInt(900000) + 100000);
        
        // Store in Redis (2 minutes expiration)
        redisTemplate.opsForValue().set("reset_code:" + email, code, Duration.ofMinutes(2));
        
        // Send email
        emailService.sendSimpleMessage(email, "Password Reset Verification Code", "Your verification code is: " + code);
    }

    @Override
    public boolean verifyCode(String email, String code) {
        String storedCode = redisTemplate.opsForValue().get("reset_code:" + email);
        if (storedCode != null && storedCode.equals(code)) {
            redisTemplate.delete("reset_code:" + email);
            return true;
        }
        return false;
    }
}
