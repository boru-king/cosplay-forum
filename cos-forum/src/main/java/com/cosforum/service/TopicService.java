package com.cosforum.service;

import com.cosforum.dto.TopicCreateRequest;
import com.cosforum.dto.TopicResponse;

import java.util.List;

public interface TopicService {
    /**
     * 获取所有话题列表
     */
    List<TopicResponse> getAllTopics(String section);

    /**
     * 获取置顶话题
     */
    List<TopicResponse> getPinnedTopics();

    /**
     * 获取精华话题
     */
    List<TopicResponse> getFeaturedTopics();

    /**
     * 将作品添加到话题
     */
    void addPostToTopic(Long postId, Long topicId);

    /**
     * 从话题中移除作品
     */
    void removePostFromTopic(Long postId, Long topicId);

    /**
     * 获取话题下的作品列表
     */
    List<Long> getTopicPostIds(Long topicId);

    /**
     * 创建话题
     */
    TopicResponse createTopic(TopicCreateRequest request);
}
