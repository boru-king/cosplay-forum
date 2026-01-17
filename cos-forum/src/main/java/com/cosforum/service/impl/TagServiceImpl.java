package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.dto.TagResponse;
import com.cosforum.entity.Tag;
import com.cosforum.mapper.TagMapper;
import com.cosforum.service.TagService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_KEY_HOT_TAGS = "cache:hot_tags:";
    private static final String CACHE_KEY_SEARCH_TAGS = "cache:search_tags:";

    public TagServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Tag getOrCreateTag(String name, String type) {
        if (name == null || name.trim().isEmpty() || type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("标签名称和类型不能为空");
        }
        String trimmedName = name.trim();
        String trimmedType = type.trim();
        Tag tag = this.getOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, trimmedName)
                .eq(Tag::getType, trimmedType));
        if (tag == null) {
            tag = new Tag();
            tag.setName(trimmedName);
            tag.setType(trimmedType);
            tag.setHotScore(0L);
            this.save(tag);
        }
        return tag;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TagResponse> getHotTags(String type, Integer limit) {
        String cacheKey = CACHE_KEY_HOT_TAGS + (type != null ? type : "all") + ":" + limit;
        
        // 尝试从缓存获取
        List<TagResponse> cached = (List<TagResponse>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .orderByDesc(Tag::getHotScore)
                .last("LIMIT " + (limit != null ? limit : 10));
        if (StringUtils.hasText(type)) {
            wrapper.eq(Tag::getType, type);
        }
        List<TagResponse> result = this.list(wrapper).stream()
                .map(tag -> TagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .type(tag.getType())
                        .hotScore(tag.getHotScore())
                        .build())
                .collect(Collectors.toList());
        
        // 写入缓存，过期时间30分钟
        redisTemplate.opsForValue().set(cacheKey, result, 30, TimeUnit.MINUTES);
        
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TagResponse> searchTags(String keyword, String type) {
        String cacheKey = CACHE_KEY_SEARCH_TAGS + keyword + ":" + (type != null ? type : "all");
        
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
        if (StringUtils.hasText(type)) {
            wrapper.eq(Tag::getType, type);
        }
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
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果没有关键词，返回热门标签
            return getHotTags(type, limit);
        }
        
        String cacheKey = "cache:suggest_tags:" + keyword + ":" + (type != null ? type : "all") + ":" + limit;
        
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
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Tag::getType, type);
        }
        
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

