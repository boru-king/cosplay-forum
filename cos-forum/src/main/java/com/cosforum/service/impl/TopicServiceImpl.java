package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.dto.TopicCreateRequest;
import com.cosforum.dto.TopicResponse;
import com.cosforum.entity.Topic;
import com.cosforum.entity.TopicPost;
import com.cosforum.mapper.TopicMapper;
import com.cosforum.mapper.TopicPostMapper;
import com.cosforum.service.TopicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {

    private final TopicPostMapper topicPostMapper;

    public TopicServiceImpl(TopicPostMapper topicPostMapper) {
        this.topicPostMapper = topicPostMapper;
    }

    @Override
    public List<TopicResponse> getAllTopics(String section) {
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<Topic>()
                .orderByDesc(Topic::getIsPinned)
                .orderByDesc(Topic::getIsFeatured)
                .orderByDesc(Topic::getCreatedAt);
        
        if (StringUtils.hasText(section)) {
            wrapper.eq(Topic::getSection, section);
        }
        
        List<Topic> topics = this.list(wrapper);
        return topics.stream()
                .map(this::buildTopicResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TopicResponse> getPinnedTopics() {
        List<Topic> topics = this.list(new LambdaQueryWrapper<Topic>()
                .eq(Topic::getIsPinned, 1)
                .orderByDesc(Topic::getCreatedAt));
        
        return topics.stream()
                .map(this::buildTopicResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TopicResponse> getFeaturedTopics() {
        List<Topic> topics = this.list(new LambdaQueryWrapper<Topic>()
                .eq(Topic::getIsFeatured, 1)
                .orderByDesc(Topic::getCreatedAt));
        
        return topics.stream()
                .map(this::buildTopicResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addPostToTopic(Long postId, Long topicId) {
        // 检查是否已存在
        long count = topicPostMapper.selectCount(
                new LambdaQueryWrapper<TopicPost>()
                        .eq(TopicPost::getPostId, postId)
                        .eq(TopicPost::getTopicId, topicId));
        
        if (count == 0) {
            TopicPost topicPost = new TopicPost();
            topicPost.setTopicId(topicId);
            topicPost.setPostId(postId);
            topicPostMapper.insert(topicPost);
        }
    }

    @Override
    @Transactional
    public void removePostFromTopic(Long postId, Long topicId) {
        topicPostMapper.delete(
                new LambdaQueryWrapper<TopicPost>()
                        .eq(TopicPost::getPostId, postId)
                        .eq(TopicPost::getTopicId, topicId));
    }

    @Override
    public List<Long> getTopicPostIds(Long topicId) {
        List<TopicPost> topicPosts = topicPostMapper.selectList(
                new LambdaQueryWrapper<TopicPost>()
                        .eq(TopicPost::getTopicId, topicId));
        
        return topicPosts.stream()
                .map(TopicPost::getPostId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TopicResponse createTopic(TopicCreateRequest request) {
        Topic topic = new Topic();
        topic.setName(request.getName());
        topic.setSection(request.getSection());
        topic.setDescription(request.getDescription());
        topic.setIsPinned(0);
        topic.setIsFeatured(0);
        topic.setCreatedAt(LocalDateTime.now());
        topic.setUpdatedAt(LocalDateTime.now());
        
        this.save(topic);
        
        return buildTopicResponse(topic);
    }

    private TopicResponse buildTopicResponse(Topic topic) {
        // 统计话题下的作品数
        long postCount = topicPostMapper.selectCount(
                new LambdaQueryWrapper<TopicPost>()
                        .eq(TopicPost::getTopicId, topic.getId()));
        
        return TopicResponse.builder()
                .id(topic.getId())
                .name(topic.getName())
                .section(topic.getSection())
                .description(topic.getDescription())
                .isPinned(topic.getIsPinned() == 1)
                .isFeatured(topic.getIsFeatured() == 1)
                .postCount((int) postCount)
                .createdAt(topic.getCreatedAt())
                .updatedAt(topic.getUpdatedAt())
                .build();
    }
}
