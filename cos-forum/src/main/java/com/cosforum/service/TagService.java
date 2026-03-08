package com.cosforum.service;

import com.cosforum.dto.TagResponse;
import com.cosforum.entity.Tag;

import java.util.List;

public interface TagService {
    Tag getOrCreateTag(String name);

    List<TagResponse> getHotTags(Integer limit, Integer days, String section);

    List<TagResponse> searchTags(String keyword);

    /**
     * 标签自动联想（用于输入框提示）
     */
    List<TagResponse> suggestTags(String keyword, Integer limit);

    void incrementTagHotScore(Long tagId);
}
