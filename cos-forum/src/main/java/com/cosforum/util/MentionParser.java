package com.cosforum.util;

import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @用户提醒解析工具
 */
@Component
public class MentionParser {

    private final UserMapper userMapper;
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([\\w\\u4e00-\\u9fa5]+)");

    public MentionParser(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 从文本中提取@的用户名列表
     */
    public List<String> extractMentions(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }

        List<String> mentions = new ArrayList<>();
        Matcher matcher = MENTION_PATTERN.matcher(text);
        while (matcher.find()) {
            String username = matcher.group(1);
            if (!mentions.contains(username)) {
                mentions.add(username);
            }
        }
        return mentions;
    }

    /**
     * 验证@的用户是否存在，并返回用户ID列表
     */
    public List<Long> validateAndGetUserIds(List<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return List.of();
        }

        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .in(User::getUsername, usernames));

        return users.stream()
                .map(User::getId)
                .collect(Collectors.toList());
    }

    /**
     * 解析文本中的@用户，返回用户ID列表（JSON格式）
     */
    public String parseAndGetUserIdsJson(String text) {
        List<String> mentions = extractMentions(text);
        if (mentions.isEmpty()) {
            return null;
        }

        List<Long> userIds = validateAndGetUserIds(mentions);
        if (userIds.isEmpty()) {
            return null;
        }

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(userIds);
        } catch (Exception e) {
            return null;
        }
    }
}
