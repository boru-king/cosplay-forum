package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import com.cosforum.dto.TagResponse;
import com.cosforum.service.TagService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/hot")
    public ApiResponse<List<TagResponse>> getHotTags(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String section) {
        return ApiResponse.success(tagService.getHotTags(limit, days, section));
    }

    @GetMapping("/search")
    public ApiResponse<List<TagResponse>> searchTags(
            @RequestParam String keyword) {
        return ApiResponse.success(tagService.searchTags(keyword));
    }

    /**
     * 标签自动联想（用于输入框提示）
     */
    @GetMapping("/suggest")
    public ApiResponse<List<TagResponse>> suggestTags(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResponse.success(tagService.suggestTags(keyword, limit));
    }
}
