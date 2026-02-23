package com.cosforum.service;

import com.cosforum.dto.TagResponse;
import com.cosforum.entity.Tag;

import java.util.List;

public interface TagService {
    Tag getOrCreateTag(String name, String type);

    List<TagResponse> getHotTags(String type, Integer limit, Integer days, String section);

    List<TagResponse> searchTags(String keyword, String type);

    /**
     * 标签自动联想（用于输入框提示）
     */
    List<TagResponse> suggestTags(String keyword, String type, Integer limit);

    void incrementTagHotScore(Long tagId);
}
