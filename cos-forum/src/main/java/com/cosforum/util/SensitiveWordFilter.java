package com.cosforum.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.entity.SensitiveWord;
import com.cosforum.mapper.SensitiveWordMapper;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.github.houbb.sensitive.word.support.allow.WordAllowSystem;
import com.github.houbb.sensitive.word.support.deny.WordDenySystem;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 敏感词过滤工具
 * 集成了 com.github.houbb:sensitive-word 高性能敏感词库
 */
@Component
public class SensitiveWordFilter {

    private final SensitiveWordMapper sensitiveWordMapper;
    
    // 核心处理类
    private volatile SensitiveWordBs sensitiveWordBs;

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
        // 从数据库加载自定义敏感词
        List<SensitiveWord> customWords = sensitiveWordMapper.selectList(new LambdaQueryWrapper<>());
        List<String> denyList = customWords.stream()
                .map(SensitiveWord::getWord)
                .collect(Collectors.toList());

        // 打印日志方便调试
        System.out.println("SensitiveWordFilter: Loaded " + denyList.size() + " words from DB.");

        // 初始化 SensitiveWordBs
        // 组合模式：内置词库 + 自定义词库
        // 我们显式创建一个 WordDenySystem 实例来获取系统默认词库
        WordDenySystem systemDeny = new WordDenySystem();
        
        this.sensitiveWordBs = SensitiveWordBs.newInstance()
                .wordDeny(() -> {
                    List<String> result = new java.util.ArrayList<>();
                    // 添加系统默认词汇
                    try {
                        result.addAll(systemDeny.deny());
                    } catch (Exception e) {
                        System.err.println("Failed to load system sensitive words: " + e.getMessage());
                    }
                    // 添加数据库自定义词汇
                    if (denyList != null) {
                        result.addAll(denyList);
                    }
                    // 打印最终加载的敏感词数量
                    System.out.println("SensitiveWordFilter: Final deny list size: " + result.size());
                    if (result.size() > 0 && result.size() < 20) {
                        System.out.println("SensitiveWordFilter: Sample words: " + result);
                    }
                    return result;
                })
                .ignoreCase(true)
                .ignoreWidth(true)
                .ignoreRepeat(false)
                .enableNumCheck(false)
                .enableEmailCheck(false)
                .enableUrlCheck(false)
                .init();
    }

    /**
     * 检查文本是否包含敏感词
     */
    public boolean containsSensitiveWord(String text) {
        if (!StringUtils.hasText(text)) {
            return false;
        }
        return sensitiveWordBs.contains(text);
    }

    /**
     * 过滤敏感词（替换为*）
     */
    public String filterSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        return sensitiveWordBs.replace(text);
    }

    /**
     * 获取文本中的敏感词列表
     */
    public List<String> findSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        return sensitiveWordBs.findAll(text);
    }

    /**
     * 记录敏感词命中（增加命中次数）
     * 使用 REQUIRES_NEW 开启新事务，确保即使主业务（如发布作品）回滚，命中计数也能保存
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordHit(String word) {
        if (!StringUtils.hasText(word)) {
            return;
        }
        
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectOne(
                new LambdaQueryWrapper<SensitiveWord>()
                        .eq(SensitiveWord::getWord, word));
        
        if (sensitiveWord != null) {
            // 如果是数据库已有的词，增加计数
            sensitiveWord.setHitCount(sensitiveWord.getHitCount() + 1);
            sensitiveWordMapper.updateById(sensitiveWord);
        } else {
            // 如果是库里的词（数据库没有），可以选择自动入库记录，或者忽略
            // 这里我们选择自动入库，以便管理员后续能看到哪些库里的词被触发了
            SensitiveWord newWord = new SensitiveWord();
            newWord.setWord(word);
            newWord.setHitCount(1L);
            newWord.setCreatedAt(LocalDateTime.now());
            try {
                sensitiveWordMapper.insert(newWord);
            } catch (Exception e) {
                // 并发情况下可能已存在，尝试更新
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
