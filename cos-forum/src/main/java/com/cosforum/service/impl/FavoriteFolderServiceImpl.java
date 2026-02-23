package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.FavoriteFolderCreateRequest;
import com.cosforum.dto.FavoriteFolderResponse;
import com.cosforum.entity.FavoriteFolder;
import com.cosforum.entity.FavoriteItem;
import com.cosforum.mapper.FavoriteFolderMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.service.FavoriteFolderService;
import com.cosforum.util.SensitiveWordFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteFolderServiceImpl extends ServiceImpl<FavoriteFolderMapper, FavoriteFolder> implements FavoriteFolderService {

    private final FavoriteItemMapper favoriteItemMapper;
    private final SensitiveWordFilter sensitiveWordFilter;

    public FavoriteFolderServiceImpl(FavoriteItemMapper favoriteItemMapper,
                                     SensitiveWordFilter sensitiveWordFilter) {
        this.favoriteItemMapper = favoriteItemMapper;
        this.sensitiveWordFilter = sensitiveWordFilter;
    }

    @Override
    @Transactional
    public Long createFolder(Long userId, FavoriteFolderCreateRequest request) {
        List<String> sensitiveWords = new ArrayList<>();
        if (StringUtils.hasText(request.getName())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getName()));
        }
        if (StringUtils.hasText(request.getDescription())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getDescription()));
        }
        if (!sensitiveWords.isEmpty()) {
            List<String> uniqueWords = sensitiveWords.stream().distinct().collect(Collectors.toList());
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(),
                    "创建收藏夹失败，包含违禁词：" + String.join(", ", uniqueWords));
        }

        // 检查是否已有同名收藏夹
        long count = this.count(new LambdaQueryWrapper<FavoriteFolder>()
                .eq(FavoriteFolder::getUserId, userId)
                .eq(FavoriteFolder::getName, request.getName()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.CONFLICT);
        }

        FavoriteFolder folder = new FavoriteFolder();
        folder.setUserId(userId);
        folder.setName(request.getName());
        folder.setDescription(request.getDescription());
        folder.setIsDefault(0); // 0表示非默认

        this.save(folder);
        return folder.getId();
    }

    @Override
    @Transactional
    public void deleteFolder(Long folderId, Long userId) {
        FavoriteFolder folder = this.getById(folderId);
        if (folder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (!folder.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (folder.getIsDefault() == 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "不能删除默认收藏夹");
        }

        // 删除收藏夹中的所有收藏项
        favoriteItemMapper.delete(new LambdaQueryWrapper<FavoriteItem>()
                .eq(FavoriteItem::getFolderId, folderId));

        // 删除收藏夹
        this.removeById(folderId);
    }

    @Override
    public List<FavoriteFolderResponse> getUserFolders(Long userId) {
        List<FavoriteFolder> folders = this.list(new LambdaQueryWrapper<FavoriteFolder>()
                .eq(FavoriteFolder::getUserId, userId)
                .orderByDesc(FavoriteFolder::getIsDefault)
                .orderByAsc(FavoriteFolder::getCreatedAt));

        return folders.stream()
                .map(folder -> buildFolderResponse(folder))
                .collect(Collectors.toList());
    }

    @Override
    public FavoriteFolderResponse getDefaultFolder(Long userId) {
        FavoriteFolder folder = this.getOne(new LambdaQueryWrapper<FavoriteFolder>()
                .eq(FavoriteFolder::getUserId, userId)
                .eq(FavoriteFolder::getIsDefault, 1));
        
        if (folder == null) {
            // 如果没有默认收藏夹，创建一个
            folder = new FavoriteFolder();
            folder.setUserId(userId);
            folder.setName("默认收藏夹");
            folder.setDescription("系统默认收藏夹");
            folder.setIsDefault(1);
            this.save(folder);
        }

        return buildFolderResponse(folder);
    }

    @Override
    public FavoriteFolderResponse getFolderById(Long folderId) {
        FavoriteFolder folder = this.getById(folderId);
        if (folder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return buildFolderResponse(folder);
    }

    private FavoriteFolderResponse buildFolderResponse(FavoriteFolder folder) {
        // 统计收藏夹中的作品数
        long itemCount = favoriteItemMapper.selectCount(new LambdaQueryWrapper<FavoriteItem>()
                .eq(FavoriteItem::getFolderId, folder.getId()));

        return FavoriteFolderResponse.builder()
                .id(folder.getId())
                .userId(folder.getUserId())
                .name(folder.getName())
                .description(folder.getDescription())
                .isDefault(folder.getIsDefault() == 1)
                .itemCount((int) itemCount)
                .createdAt(folder.getCreatedAt())
                .updatedAt(folder.getUpdatedAt())
                .build();
    }
}
