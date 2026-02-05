package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ApiResponse;
import com.cosforum.entity.SensitiveWord;
import com.cosforum.mapper.SensitiveWordMapper;
import com.cosforum.util.SensitiveWordFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/sensitive-words")
@PreAuthorize("hasRole('ADMIN')")
public class SensitiveWordController {

    private final SensitiveWordMapper sensitiveWordMapper;
    private final SensitiveWordFilter sensitiveWordFilter;

    public SensitiveWordController(SensitiveWordMapper sensitiveWordMapper, SensitiveWordFilter sensitiveWordFilter) {
        this.sensitiveWordMapper = sensitiveWordMapper;
        this.sensitiveWordFilter = sensitiveWordFilter;
    }

    @GetMapping
    public ApiResponse<IPage<SensitiveWord>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        
        Page<SensitiveWord> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(SensitiveWord::getWord, keyword);
        }
        wrapper.orderByDesc(SensitiveWord::getCreatedAt);
        
        return ApiResponse.success(sensitiveWordMapper.selectPage(p, wrapper));
    }

    @PostMapping
    public ApiResponse<Void> add(@RequestBody SensitiveWord sensitiveWord) {
        sensitiveWord.setHitCount(0L);
        sensitiveWord.setCreatedAt(LocalDateTime.now());
        sensitiveWordMapper.insert(sensitiveWord);
        // 刷新缓存
        sensitiveWordFilter.loadSensitiveWords();
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sensitiveWordMapper.deleteById(id);
        // 刷新缓存
        sensitiveWordFilter.loadSensitiveWords();
        return ApiResponse.success(null);
    }
    
    @PostMapping("/refresh")
    public ApiResponse<Void> refresh() {
        sensitiveWordFilter.loadSensitiveWords();
        return ApiResponse.success(null);
    }
}
