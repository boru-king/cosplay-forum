package com.cosforum.service;

public interface EmailService {
    void sendSimpleMessage(String to, String subject, String text);
}
