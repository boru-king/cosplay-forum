package com.cosforum.service;

import com.cosforum.dto.FavoriteFolderCreateRequest;
import com.cosforum.dto.FavoriteFolderResponse;

import java.util.List;

public interface FavoriteFolderService {
    /**
     * 创建收藏夹
     */
    Long createFolder(Long userId, FavoriteFolderCreateRequest request);

    /**
     * 删除收藏夹
     */
    void deleteFolder(Long folderId, Long userId);

    /**
     * 获取用户的收藏夹列表
     */
    List<FavoriteFolderResponse> getUserFolders(Long userId);

    /**
     * 获取用户的默认收藏夹
     */
    FavoriteFolderResponse getDefaultFolder(Long userId);

    /**
     * 根据ID获取收藏夹详情
     */
    FavoriteFolderResponse getFolderById(Long folderId);
}
