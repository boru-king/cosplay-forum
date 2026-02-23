package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.entity.SearchHistory;
import com.cosforum.mapper.SearchHistoryMapper;
import com.cosforum.service.SearchHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchHistoryServiceImpl extends ServiceImpl<SearchHistoryMapper, SearchHistory> implements SearchHistoryService {

    @Override
    @Transactional
    public void recordSearch(Long userId, String keyword) {
        // 如果没有用户ID，或者关键词为空，不记录
        if (userId == null || keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        
        String trimmedKeyword = keyword.trim();
        
        // 查找是否已有该关键词的搜索记录
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<SearchHistory>()
                .eq(userId != null, SearchHistory::getUserId, userId)
                .eq(SearchHistory::getKeyword, trimmedKeyword);
        
        SearchHistory history = this.getOne(wrapper);
        
        if (history != null) {
            // 更新搜索次数和时间
            history.setCount(history.getCount() + 1);
            history.setLastSearchAt(LocalDateTime.now());
            this.updateById(history);
        } else {
            // 创建新的搜索记录
            history = new SearchHistory();
            history.setUserId(userId);
            history.setKeyword(trimmedKeyword);
            history.setCount(1);
            history.setLastSearchAt(LocalDateTime.now());
            this.save(history);
        }
    }

    @Override
    public List<String> getUserSearchHistory(Long userId, Integer limit) {
        if (userId == null) {
            return List.of();
        }
        
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getUserId, userId)
                .orderByDesc(SearchHistory::getLastSearchAt)
                .last("LIMIT " + (limit != null && limit > 0 ? limit : 10));
        
        List<SearchHistory> histories = this.list(wrapper);
        return histories.stream()
                .map(SearchHistory::getKeyword)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getHotSearchKeywords(Integer limit) {
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<SearchHistory>()
                .orderByDesc(SearchHistory::getCount)
                .orderByDesc(SearchHistory::getLastSearchAt)
                .last("LIMIT " + (limit != null && limit > 0 ? limit : 10));
        
        List<SearchHistory> histories = this.list(wrapper);
        return histories.stream()
                .map(SearchHistory::getKeyword)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void clearUserSearchHistory(Long userId) {
        if (userId == null) {
            return;
        }
        this.remove(new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getUserId, userId));
    }
}
