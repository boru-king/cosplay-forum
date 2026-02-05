package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.entity.Comment;
import com.cosforum.entity.CommentLike;
import com.cosforum.entity.FavoriteItem;
import com.cosforum.entity.Post;
import com.cosforum.entity.PostLike;
import com.cosforum.mapper.CommentLikeMapper;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.service.InteractionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InteractionServiceImpl implements InteractionService {

    private final PostLikeMapper postLikeMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final CommentMapper commentMapper;
    private final FavoriteItemMapper favoriteItemMapper;
    private final PostMapper postMapper;
    private final com.cosforum.service.NotifyService notifyService;
    private final com.cosforum.mapper.UserMapper userMapper;

    public InteractionServiceImpl(PostLikeMapper postLikeMapper,
                                  CommentLikeMapper commentLikeMapper,
                                  CommentMapper commentMapper,
                                  FavoriteItemMapper favoriteItemMapper,
                                  PostMapper postMapper,
                                  com.cosforum.service.NotifyService notifyService,
                                  com.cosforum.mapper.UserMapper userMapper) {
        this.postLikeMapper = postLikeMapper;
        this.commentLikeMapper = commentLikeMapper;
        this.commentMapper = commentMapper;
        this.favoriteItemMapper = favoriteItemMapper;
        this.postMapper = postMapper;
        this.notifyService = notifyService;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void toggleLike(Long postId, Long userId) {
        PostLike existing = postLikeMapper.selectOne(
                new LambdaQueryWrapper<PostLike>()
                        .eq(PostLike::getPostId, postId)
                        .eq(PostLike::getUserId, userId));

        Post post = postMapper.selectById(postId);
        if (post == null) {
            return;
        }

        if (existing != null) {
            // 取消点赞
            postLikeMapper.deleteById(existing);
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        } else {
            // 添加点赞
            PostLike postLike = new PostLike();
            postLike.setPostId(postId);
            postLike.setUserId(userId);
            postLikeMapper.insert(postLike);
            post.setLikeCount(post.getLikeCount() + 1);
            
            // 发送通知
            if (!post.getAuthorId().equals(userId)) {
                com.cosforum.entity.User liker = userMapper.selectById(userId);
                String likerName = liker != null ? (liker.getNickname() != null ? liker.getNickname() : liker.getUsername()) : "有人";
                String content = String.format("%s 点赞了您的作品《%s》", likerName, post.getTitle());
                notifyService.sendNotify(post.getAuthorId(), "like", postId, content);
            }
        }
        postMapper.updateById(post);
    }

    @Override
    @Transactional
    public void toggleCommentLike(Long commentId, Long userId) {
        CommentLike existing = commentLikeMapper.selectOne(
                new LambdaQueryWrapper<CommentLike>()
                        .eq(CommentLike::getCommentId, commentId)
                        .eq(CommentLike::getUserId, userId));

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return;
        }

        if (existing != null) {
            // 取消点赞
            commentLikeMapper.deleteById(existing);
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            
            // 同时减少作品的点赞数
            Post post = postMapper.selectById(comment.getPostId());
            if (post != null) {
                post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
                postMapper.updateById(post);
            }
        } else {
            // 添加点赞
            CommentLike commentLike = new CommentLike();
            commentLike.setCommentId(commentId);
            commentLike.setUserId(userId);
            commentLikeMapper.insert(commentLike);
            comment.setLikeCount(comment.getLikeCount() + 1);
            
            // 同时增加作品的点赞数
            Post post = postMapper.selectById(comment.getPostId());
            if (post != null) {
                post.setLikeCount(post.getLikeCount() + 1);
                postMapper.updateById(post);
            }
            
            // 发送通知
            if (!comment.getUserId().equals(userId)) {
                com.cosforum.entity.User liker = userMapper.selectById(userId);
                String likerName = liker != null ? (liker.getNickname() != null ? liker.getNickname() : liker.getUsername()) : "有人";
                String content = String.format("%s 点赞了您的评论", likerName);
                notifyService.sendNotify(comment.getUserId(), "like", comment.getId(), content);
            }
        }
        commentMapper.updateById(comment);
    }

    @Override
    @Transactional
    public void addFavorite(Long postId, Long userId, Long folderId) {
        // 检查是否已收藏
        long exists = favoriteItemMapper.selectCount(
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getPostId, postId)
                        .eq(FavoriteItem::getUserId, userId)
                        .eq(FavoriteItem::getFolderId, folderId));
        if (exists > 0) {
            return; // 已收藏，直接返回
        }

        FavoriteItem item = new FavoriteItem();
        item.setPostId(postId);
        item.setUserId(userId);
        item.setFolderId(folderId);
        favoriteItemMapper.insert(item);

        // 更新作品收藏数
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setFavCount(post.getFavCount() + 1);
            postMapper.updateById(post);
            
            // 发送通知
            if (!post.getAuthorId().equals(userId)) {
                com.cosforum.entity.User user = userMapper.selectById(userId);
                String userName = user != null ? (user.getNickname() != null ? user.getNickname() : user.getUsername()) : "有人";
                String content = String.format("%s 收藏了您的作品《%s》", userName, post.getTitle());
                notifyService.sendNotify(post.getAuthorId(), "favorite", postId, content);
            }
        }
    }

    @Override
    @Transactional
    public void removeFavorite(Long postId, Long userId, Long folderId) {
        favoriteItemMapper.delete(
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getPostId, postId)
                        .eq(FavoriteItem::getUserId, userId)
                        .eq(FavoriteItem::getFolderId, folderId));

        // 更新作品收藏数
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setFavCount(Math.max(0, post.getFavCount() - 1));
            postMapper.updateById(post);
        }
    }

    @Override
    @Transactional
    public void removeAllFavorites(Long postId, Long userId) {
        // 查询该用户对该作品的所有收藏记录
        List<FavoriteItem> favoriteItems = favoriteItemMapper.selectList(
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getPostId, postId)
                        .eq(FavoriteItem::getUserId, userId));
        
        if (favoriteItems.isEmpty()) {
            return; // 没有收藏记录，直接返回
        }
        
        // 删除所有收藏记录
        int deletedCount = favoriteItems.size();
        favoriteItemMapper.delete(
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getPostId, postId)
                        .eq(FavoriteItem::getUserId, userId));

        // 更新作品收藏数
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setFavCount(Math.max(0, post.getFavCount() - deletedCount));
            postMapper.updateById(post);
        }
    }
}
