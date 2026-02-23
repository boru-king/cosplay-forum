package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.dto.TagResponse;
import com.cosforum.entity.Tag;
import com.cosforum.mapper.PostTagMapper;
import com.cosforum.mapper.TagMapper;
import com.cosforum.service.TagService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final PostTagMapper postTagMapper;
    private static final String CACHE_KEY_HOT_TAGS = "cache:hot_tags:";
    private static final String CACHE_KEY_SEARCH_TAGS = "cache:search_tags:";

    public TagServiceImpl(RedisTemplate<String, Object> redisTemplate, PostTagMapper postTagMapper) {
        this.redisTemplate = redisTemplate;
        this.postTagMapper = postTagMapper;
    }

    @Override
    public Tag getOrCreateTag(String name, String type) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("标签名称不能为空");
        }
        String trimmedName = name.trim();
        String trimmedType = (type != null && !type.trim().isEmpty()) ? type.trim() : "general";
        // 由于数据库对 name 有唯一约束（uk_tag_name），这里按 name 唯一处理
        Tag existing = this.getOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, trimmedName));
        if (existing != null) {
            return existing;
        }
        Tag tag = new Tag();
        tag.setName(trimmedName);
        tag.setType(trimmedType);
        tag.setHotScore(0L);
        try {
            this.save(tag);
            return tag;
        } catch (DuplicateKeyException e) {
            // 并发或已存在的情况下，回查后返回，避免违反唯一约束
            return this.getOne(new LambdaQueryWrapper<Tag>()
                    .eq(Tag::getName, trimmedName));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TagResponse> getHotTags(String type, Integer limit, Integer days, String section) {
        // 统一标签系统，忽略 type 参数
        int limitVal = (limit != null ? limit : 10);
        
        // 构建包含所有参数的缓存键
        String cacheKey = CACHE_KEY_HOT_TAGS + "all:" + limitVal + 
                         ":days:" + (days != null ? days : "all") + 
                         ":sec:" + (section != null ? section : "all");
        
        // 尝试从缓存获取
        List<TagResponse> cached = (List<TagResponse>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询（使用带权重的聚合查询）
        List<Map<String, Object>> topTagMaps = postTagMapper.selectWeightedHotTags(days, section, limitVal);
        
        List<TagResponse> result;
        if (topTagMaps != null && !topTagMaps.isEmpty()) {
            result = new ArrayList<>();
            for (Map<String, Object> m : topTagMaps) {
                Long tagId = Long.valueOf(m.get("tag_id").toString());
                String tagName = (String) m.get("name");
                String tagType = (String) m.get("type");
                // 获取加权后的分数，如果没有则使用使用次数
                Object scoreObj = m.get("weighted_score");
                if (scoreObj == null) {
                    scoreObj = m.get("usage_count");
                }
                // 转换分数，处理可能的类型（Double, BigDecimal, Long等）
                Long hotScore = 0L;
                if (scoreObj instanceof Number) {
                    hotScore = ((Number) scoreObj).longValue();
                }
                
                result.add(TagResponse.builder()
                        .id(tagId)
                        .name(tagName)
                        .type(tagType)
                        .hotScore(hotScore)
                        .build());
            }
        } else {
            // Fallback: 如果 post_tag 表为空，直接查询 Tag 表（仅当无筛选条件时）
            if (days == null && section == null) {
                LambdaQueryWrapper<Tag> fallbackWrapper = new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getHotScore)
                        .last("LIMIT " + limitVal);
                List<Tag> tags = this.list(fallbackWrapper);
                result = tags.stream()
                        .map(tag -> TagResponse.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .type(tag.getType())
                                .hotScore(tag.getHotScore())
                                .build())
                        .collect(Collectors.toList());
            } else {
                result = new ArrayList<>();
            }
        }
        
        // 写入缓存，过期时间30分钟
        redisTemplate.opsForValue().set(cacheKey, result, 30, TimeUnit.MINUTES);
        
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TagResponse> searchTags(String keyword, String type) {
        // 统一标签系统，忽略 type 参数
        String cacheKey = CACHE_KEY_SEARCH_TAGS + keyword + ":all";
        
        // 尝试从缓存获取
        List<TagResponse> cached = (List<TagResponse>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .like(Tag::getName, keyword)
                .orderByDesc(Tag::getHotScore)
                .last("LIMIT 20");
        
        List<TagResponse> result = this.list(wrapper).stream()
                .map(tag -> TagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .type(tag.getType())
                        .hotScore(tag.getHotScore())
                        .build())
                .collect(Collectors.toList());
        
        // 写入缓存，过期时间10分钟
        redisTemplate.opsForValue().set(cacheKey, result, 10, TimeUnit.MINUTES);
        
        return result;
    }

    @Override
    public void incrementTagHotScore(Long tagId) {
        Tag tag = this.getById(tagId);
        if (tag != null) {
            tag.setHotScore(tag.getHotScore() + 1);
            this.updateById(tag);
            // 清除相关缓存
            redisTemplate.delete(redisTemplate.keys(CACHE_KEY_HOT_TAGS + "*"));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TagResponse> suggestTags(String keyword, String type, Integer limit) {
        // 统一标签系统，忽略 type 参数
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果没有关键词，返回热门标签
            return getHotTags(null, limit, null, null);
        }
        
        String cacheKey = "cache:suggest_tags:" + keyword + ":all:" + limit;
        
        // 尝试从缓存获取
        List<TagResponse> cached = (List<TagResponse>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询（优先匹配开头，然后匹配包含）
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .and(w -> w.likeLeft(Tag::getName, keyword)  // 开头匹配
                        .or().like(Tag::getName, keyword))    // 包含匹配
                .orderByDesc(Tag::getHotScore)
                .last("LIMIT " + (limit != null && limit > 0 ? limit : 10));
        
        List<TagResponse> result = this.list(wrapper).stream()
                .map(tag -> TagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .type(tag.getType())
                        .hotScore(tag.getHotScore())
                        .build())
                .collect(Collectors.toList());
        
        // 写入缓存，过期时间5分钟
        redisTemplate.opsForValue().set(cacheKey, result, 5, TimeUnit.MINUTES);
        
        return result;
    }
}
