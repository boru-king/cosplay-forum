package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import com.cosforum.dto.TopicCreateRequest;
import com.cosforum.dto.TopicResponse;
import com.cosforum.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    /**
     * 获取所有话题
     */
    @GetMapping
    public ApiResponse<List<TopicResponse>> getAllTopics(
            @RequestParam(required = false) String section) {
        List<TopicResponse> topics = topicService.getAllTopics(section);
        return ApiResponse.success(topics);
    }

    /**
     * 获取置顶话题
     */
    @GetMapping("/pinned")
    public ApiResponse<List<TopicResponse>> getPinnedTopics() {
        List<TopicResponse> topics = topicService.getPinnedTopics();
        return ApiResponse.success(topics);
    }

    /**
     * 获取精华话题
     */
    @GetMapping("/featured")
    public ApiResponse<List<TopicResponse>> getFeaturedTopics() {
        List<TopicResponse> topics = topicService.getFeaturedTopics();
        return ApiResponse.success(topics);
    }

    /**
     * 获取话题下的作品ID列表
     */
    @GetMapping("/{topicId}/posts")
    public ApiResponse<List<Long>> getTopicPosts(@PathVariable Long topicId) {
        List<Long> postIds = topicService.getTopicPostIds(topicId);
        return ApiResponse.success(postIds);
    }

    /**
     * 创建话题
     */
    @PostMapping
    public ApiResponse<TopicResponse> createTopic(@Valid @RequestBody TopicCreateRequest request) {
        TopicResponse topic = topicService.createTopic(request);
        return ApiResponse.success(topic);
    }
}
