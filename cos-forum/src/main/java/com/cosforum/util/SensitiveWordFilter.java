package com.cosforum.util;

import com.cosforum.entity.SensitiveWord;
import com.cosforum.mapper.SensitiveWordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 敏感词过滤工具
 */
@Component
public class SensitiveWordFilter {

    private final SensitiveWordMapper sensitiveWordMapper;
    private Set<String> sensitiveWords = new HashSet<>();
    private Map<String, Integer> wordLevels = new HashMap<>();

    public SensitiveWordFilter(SensitiveWordMapper sensitiveWordMapper) {
        this.sensitiveWordMapper = sensitiveWordMapper;
    }

    @PostConstruct
    public void init() {
        loadSensitiveWords();
    }

    /**
     * 加载敏感词库
     */
    public void loadSensitiveWords() {
        List<SensitiveWord> words = sensitiveWordMapper.selectList(new LambdaQueryWrapper<>());
        sensitiveWords = words.stream()
                .map(SensitiveWord::getWord)
                .collect(Collectors.toSet());
        wordLevels = words.stream()
                .collect(Collectors.toMap(
                        SensitiveWord::getWord,
                        SensitiveWord::getLevel,
                        (v1, v2) -> v1
                ));
    }

    /**
     * 检查文本是否包含敏感词
     */
    public boolean containsSensitiveWord(String text) {
        if (!StringUtils.hasText(text)) {
            return false;
        }
        String lowerText = text.toLowerCase();
        return sensitiveWords.stream().anyMatch(lowerText::contains);
    }

    /**
     * 过滤敏感词（替换为*）
     */
    public String filterSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        
        String result = text;
        for (String word : sensitiveWords) {
            if (result.toLowerCase().contains(word.toLowerCase())) {
                String replacement = "*".repeat(word.length());
                result = result.replaceAll("(?i)" + word, replacement);
            }
        }
        return result;
    }

    /**
     * 获取文本中的敏感词列表
     */
    public List<String> findSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        
        String lowerText = text.toLowerCase();
        return sensitiveWords.stream()
                .filter(word -> lowerText.contains(word.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * 记录敏感词命中（增加命中次数）
     */
    public void recordHit(String word) {
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectOne(
                new LambdaQueryWrapper<SensitiveWord>()
                        .eq(SensitiveWord::getWord, word));
        if (sensitiveWord != null) {
            sensitiveWord.setHitCount(sensitiveWord.getHitCount() + 1);
            sensitiveWordMapper.updateById(sensitiveWord);
        }
    }
}
