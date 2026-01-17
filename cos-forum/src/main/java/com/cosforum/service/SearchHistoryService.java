package com.cosforum.service;

import com.cosforum.dto.TagResponse;

import java.util.List;

public interface SearchHistoryService {
    /**
     * 记录搜索历史
     */
    void recordSearch(Long userId, String keyword);

    /**
     * 获取用户的搜索历史
     */
    List<String> getUserSearchHistory(Long userId, Integer limit);

    /**
     * 获取热门搜索关键词
     */
    List<String> getHotSearchKeywords(Integer limit);

    /**
     * 清除用户的搜索历史
     */
    void clearUserSearchHistory(Long userId);
}
