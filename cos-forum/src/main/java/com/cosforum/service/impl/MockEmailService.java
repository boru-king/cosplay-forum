package com.cosforum.service.impl;

import com.cosforum.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MockEmailService implements EmailService {
    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        log.info("Mock Email Sent to: {}", to);
        log.info("Subject: {}", subject);
        log.info("Content: {}", text);
    }
}
