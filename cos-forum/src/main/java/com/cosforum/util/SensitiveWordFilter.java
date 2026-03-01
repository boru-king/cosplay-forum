package com.cosforum.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.entity.SensitiveWord;
import com.cosforum.mapper.SensitiveWordMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 敏感词过滤工具
 * 集成了腾讯离线敏感词库
 * 采用 DFA 算法，支持抗干扰匹配（忽略空格、特殊符号等）
 */
@Component
public class SensitiveWordFilter {

    private final SensitiveWordMapper sensitiveWordMapper;

    // 字典树根节点
    private final Map<Character, Object> dictionary = new HashMap<>();
    
    // 干扰字符集：在匹配时会被忽略
    private final Set<Character> skipChars = Set.of(
            ' ', '*', '-', '_', '.', ',', '/', '\\', '(', ')', '[', ']', '{', '}', '+', '=', '&', '^', '%', '$', '#', '@', '!', '~', '`', '<', '>', '?', '|'
    );

    public SensitiveWordFilter(SensitiveWordMapper sensitiveWordMapper) {
        this.sensitiveWordMapper = sensitiveWordMapper;
    }

    @PostConstruct
    public void init() {
        loadSensitiveWords();
    }

    /**
     * 加载/刷新敏感词库
     */
    public synchronized void loadSensitiveWords() {
        dictionary.clear();
        Set<String> allWords = new HashSet<>();

        // 1. 仅加载 sensitive_words_lines.txt
        String fileName = "sensitive_words_lines.txt";
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            if (resource.exists()) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (StringUtils.hasText(line)) {
                            // 保持对可能分隔符的处理，但以行为主
                            String[] parts = line.split("[、,\\s]+");
                            for (String p : parts) {
                                if (StringUtils.hasText(p)) allWords.add(p.trim());
                            }
                        }
                    }
                }
                System.out.println("SensitiveWordFilter: Loaded words from " + fileName);
            } else {
                System.err.println("SensitiveWordFilter: CRITICAL - " + fileName + " NOT FOUND in resources!");
            }
        } catch (Exception e) {
            System.err.println("SensitiveWordFilter: Error reading " + fileName + ": " + e.getMessage());
        }

        // 2. 合并数据库词库
        try {
            List<SensitiveWord> dbWords = sensitiveWordMapper.selectList(new LambdaQueryWrapper<>());
            if (dbWords != null) {
                for (SensitiveWord sw : dbWords) {
                    if (StringUtils.hasText(sw.getWord())) allWords.add(sw.getWord().trim());
                }
            }
        } catch (Exception ignored) {}

        // 3. 构建 DFA 树
        int count = 0;
        for (String word : allWords) {
            if (word.length() > 0) {
                addWordToDFA(word.toLowerCase());
                count++;
            }
        }
        
        System.out.println("SensitiveWordFilter: Initialization completed. Total unique words: " + count);
        
        // 核心词检测自检
        if (containsSensitiveWord("法轮功") || containsSensitiveWord("法.轮.功") || containsSensitiveWord("sb")) {
            System.out.println("SensitiveWordFilter: Self-test PASSED.");
        } else {
            System.err.println("SensitiveWordFilter: Self-test FAILED! Please check if words exist in dictionary.");
        }
    }

    private void addWordToDFA(String word) {
        Map<Character, Object> currentMap = dictionary;
        for (int i = 0; i < word.length(); i++) {
            char keyChar = word.charAt(i);
            Object wordMap = currentMap.get(keyChar);
            if (wordMap != null) {
                currentMap = (Map<Character, Object>) wordMap;
            } else {
                Map<Character, Object> newMap = new HashMap<>();
                newMap.put('$', false);
                currentMap.put(keyChar, newMap);
                currentMap = newMap;
            }
            if (i == word.length() - 1) {
                currentMap.put('$', true);
            }
        }
    }

    /**
     * 检查是否包含敏感词 (支持忽略干扰字符)
     */
    public boolean containsSensitiveWord(String text) {
        if (!StringUtils.hasText(text)) return false;
        String lowerText = text.toLowerCase();
        for (int i = 0; i < lowerText.length(); i++) {
            if (checkDFA(lowerText, i) > 0) return true;
        }
        return false;
    }

    /**
     * 过滤敏感词 (支持忽略干扰字符进行替换)
     */
    public String filterSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) return text;
        StringBuilder sb = new StringBuilder(text);
        String lowerText = text.toLowerCase();
        for (int i = 0; i < lowerText.length(); i++) {
            int length = checkDFA(lowerText, i);
            if (length > 0) {
                // 替换原文本中对应的长度
                for (int j = 0; j < length; j++) {
                    sb.setCharAt(i + j, '*');
                }
                i = i + length - 1;
            }
        }
        return sb.toString();
    }

    public List<String> findSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) return List.of();
        List<String> found = new ArrayList<>();
        String lowerText = text.toLowerCase();
        for (int i = 0; i < lowerText.length(); i++) {
            int length = checkDFA(lowerText, i);
            if (length > 0) {
                found.add(text.substring(i, i + length));
                i = i + length - 1;
            }
        }
        return found;
    }

    /**
     * 核心 DFA 匹配逻辑：支持在搜索过程中动态跳过干扰字符
     */
    private int checkDFA(String text, int beginIndex) {
        Map<Character, Object> currentMap = dictionary;
        int matchFlag = 0; // 实际匹配到的字符数（包含跳过的字符）
        int lastMatchLength = 0;
        
        for (int i = beginIndex; i < text.length(); i++) {
            char keyChar = text.charAt(i);
            
            // 如果是干扰字符，增加长度但继续匹配
            if (skipChars.contains(keyChar)) {
                matchFlag++;
                continue;
            }
            
            currentMap = (Map<Character, Object>) currentMap.get(keyChar);
            if (currentMap != null) {
                matchFlag++;
                if ((Boolean) currentMap.get('$')) {
                    lastMatchLength = matchFlag;
                }
            } else {
                break;
            }
        }
        return lastMatchLength;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordHit(String word) {
        if (!StringUtils.hasText(word)) return;
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectOne(
                new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getWord, word));
        if (sensitiveWord != null) {
            sensitiveWord.setHitCount(sensitiveWord.getHitCount() + 1);
            sensitiveWordMapper.updateById(sensitiveWord);
        } else {
            SensitiveWord newWord = new SensitiveWord();
            newWord.setWord(word);
            newWord.setHitCount(1L);
            newWord.setCreatedAt(LocalDateTime.now());
            try {
                sensitiveWordMapper.insert(newWord);
            } catch (Exception e) {
                SensitiveWord existing = sensitiveWordMapper.selectOne(
                    new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getWord, word));
                if (existing != null) {
                    existing.setHitCount(existing.getHitCount() + 1);
                    sensitiveWordMapper.updateById(existing);
                }
            }
        }
    }
}
