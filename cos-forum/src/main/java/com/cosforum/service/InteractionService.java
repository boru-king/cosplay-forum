package com.cosforum.service;

public interface InteractionService {
    void toggleLike(Long postId, Long userId);

    void toggleCommentLike(Long commentId, Long userId);

    void addFavorite(Long postId, Long userId, Long folderId);

    void removeFavorite(Long postId, Long userId, Long folderId);

    void removeAllFavorites(Long postId, Long userId);
}
