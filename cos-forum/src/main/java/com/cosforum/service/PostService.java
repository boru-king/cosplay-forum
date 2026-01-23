package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.PostCreateRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PostUpdateRequest;

public interface PostService {
    Long createPost(Long authorId, PostCreateRequest request);

    void updatePost(Long postId, Long authorId, PostUpdateRequest request);

    void deletePost(Long postId, Long authorId);

    PostResponse getPostById(Long postId, Long currentUserId);

    IPage<PostResponse> queryPosts(PostQueryRequest request, Long currentUserId);

    void incrementViewCount(Long postId);

    void incrementCommentCount(Long postId);

    void decrementCommentCount(Long postId);

    void calculateHotScore(Long postId);

    IPage<PostResponse> getUserFavorites(Long userId, Integer page, Integer pageSize);

    IPage<PostResponse> getFavoritesByFolder(Long userId, Long folderId, Integer page, Integer pageSize);
}

