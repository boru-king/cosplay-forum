package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.dto.TagResponse;
import com.cosforum.entity.PostTag;
import com.cosforum.entity.Tag;
import com.cosforum.mapper.PostTagMapper;
import com.cosforum.mapper.TagMapper;
import com.cosforum.service.TagService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
        if (name == null || name.trim().isEmpty() || type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("标签名称和类型不能为空");
        }
        String trimmedName = name.trim();
        String trimmedType = type.trim();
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
    public List<TagResponse> getHotTags(String type, Integer limit) {
        String cacheKey = CACHE_KEY_HOT_TAGS + (type != null ? type : "all") + ":" + limit;
        
        // 尝试从缓存获取
        List<TagResponse> cached = (List<TagResponse>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询
        List<TagResponse> result;
        int limitVal = (limit != null ? limit : 10);
        
        if (type == null) {
            // 如果不限制类型，直接统计 post_tag 表中出现次数最多的标签
            // SELECT tag_id, COUNT(*) as count FROM post_tag GROUP BY tag_id ORDER BY count DESC LIMIT #{limit}
            QueryWrapper<PostTag> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("tag_id", "count(*) as count")
                    .groupBy("tag_id")
                    .orderByDesc("count")
                    .last("LIMIT " + limitVal);
            
            List<Map<String, Object>> topTagMaps = postTagMapper.selectMaps(queryWrapper);
            
            if (topTagMaps != null && !topTagMaps.isEmpty()) {
                List<Long> tagIds = topTagMaps.stream()
                        .map(m -> Long.valueOf(m.get("tag_id").toString()))
                        .collect(Collectors.toList());
                
                // 批量获取标签详情
                List<Tag> tags = this.listByIds(tagIds);
                Map<Long, Tag> tagMap = tags.stream()
                        .collect(Collectors.toMap(Tag::getId, t -> t));
                
                // 按照 count 排序的顺序构建结果
                result = new ArrayList<>();
                for (Map<String, Object> m : topTagMaps) {
                    Long tagId = Long.valueOf(m.get("tag_id").toString());
                    Long count = Long.valueOf(m.get("count").toString());
                    Tag tag = tagMap.get(tagId);
                    if (tag != null) {
                        result.add(TagResponse.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .type(tag.getType())
                                .hotScore(count) // 使用使用次数作为热度分展示
                                .build());
                    }
                }
            } else {
                result = Collections.emptyList();
            }
        } else {
            // 如果限制类型，暂时保持原有逻辑（或者需要更复杂的 join 查询）
            // 为了保持一致性，这里仍然使用 hotScore 字段，但后续建议也迁移到 usage count
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                    .eq(Tag::getType, type)
                    .orderByDesc(Tag::getHotScore)
                    .last("LIMIT " + limitVal);
            
            result = this.list(wrapper).stream()
                    .map(tag -> TagResponse.builder()
                            .id(tag.getId())
                            .name(tag.getName())
                            .type(tag.getType())
                            .hotScore(tag.getHotScore())
                            .build())
                    .collect(Collectors.toList());
        }
        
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
