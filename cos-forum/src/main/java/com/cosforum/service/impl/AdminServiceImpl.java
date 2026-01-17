package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.entity.Comment;
import com.cosforum.entity.Post;
import com.cosforum.entity.PostLike;
import com.cosforum.entity.User;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AdminService;
import com.cosforum.service.PostService;
import com.cosforum.util.OpLogUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private final PostMapper postMapper;
    private final PostService postService;
    private final UserMapper userMapper;
    private final PostLikeMapper postLikeMapper;
    private final FavoriteItemMapper favoriteItemMapper;
    private final CommentMapper commentMapper;
    private final OpLogUtil opLogUtil;  // 新增：声明 OpLogUtil 字段

    public AdminServiceImpl(
            PostMapper postMapper,
            PostService postService,
            UserMapper userMapper,
            PostLikeMapper postLikeMapper,
            FavoriteItemMapper favoriteItemMapper,
            CommentMapper commentMapper,
            OpLogUtil opLogUtil) {  // 新增：构造函数参数
        this.postMapper = postMapper;
        this.postService = postService;
        this.userMapper = userMapper;
        this.postLikeMapper = postLikeMapper;
        this.favoriteItemMapper = favoriteItemMapper;
        this.commentMapper = commentMapper;
        this.opLogUtil = opLogUtil;  // 新增：赋值操作
    }

    @Override
    @Transactional
    public void auditPost(Long postId, PostAuditRequest request) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        if (request.getAuditStatus() != 1 && request.getAuditStatus() != 2) {
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }

        post.setAuditStatus(request.getAuditStatus());
        if (request.getAuditStatus() == 2 && request.getAuditReason() != null) {
            post.setAuditReason(request.getAuditReason());
        } else if (request.getAuditStatus() == 1) {
            post.setAuditReason(null);
        }

        postMapper.updateById(post);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("auditStatus", request.getAuditStatus());
        detail.put("auditReason", request.getAuditReason());
        opLogUtil.log(null, "post:audit", detail);
    }

    @Override
    public IPage<PostResponse> getPendingPosts(PostQueryRequest request) {
        PostQueryRequest auditRequest = new PostQueryRequest();
        auditRequest.setPage(request.getPage());
        auditRequest.setPageSize(request.getPageSize());
        auditRequest.setAuditStatus(0); // 待审核
        return postService.queryPosts(auditRequest, null);
    }

    @Override
    @Transactional
    public void deleteViolationPost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 软删除
        post.setStatus(1); // 标记为下架
        post.setAuditStatus(2); // 标记为驳回
        post.setAuditReason("违规内容，已下架");
        postMapper.updateById(post);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("reason", "违规内容，已下架");
        opLogUtil.log(null, "post:delete_violation", detail);
    }

    @Override
    @Transactional
    public void banUser(Long userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        user.setStatus(1); // 1表示封禁
        userMapper.updateById(user);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        detail.put("reason", reason);
        opLogUtil.log(null, "user:ban", detail);
    }

    @Override
    @Transactional
    public void unbanUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        user.setStatus(0); // 0表示正常
        userMapper.updateById(user);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        opLogUtil.log(null, "user:unban", detail);
    }

    @Override
    public StatisticsResponse getStatistics() {
        // 用户统计
        long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<User>());
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long activeUsers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getLastLoginAt, thirtyDaysAgo));
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long newUsersToday = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreatedAt, todayStart));

        // 作品统计
        long totalPosts = postMapper.selectCount(new LambdaQueryWrapper<Post>());
        long publishedPosts = postMapper.selectCount(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuditStatus, 1)
                        .eq(Post::getStatus, 0));
        long pendingPosts = postMapper.selectCount(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuditStatus, 0));
        long rejectedPosts = postMapper.selectCount(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuditStatus, 2));

        // 互动统计
        long totalLikes = postLikeMapper.selectCount(new LambdaQueryWrapper<PostLike>());
        long totalFavorites = favoriteItemMapper.selectCount(new LambdaQueryWrapper<>());
        long totalComments = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getStatus, 0));

        // 总浏览量（所有作品的viewCount之和）
        long totalViews = postMapper.selectList(new LambdaQueryWrapper<Post>())
                .stream()
                .mapToLong(Post::getViewCount)
                .sum();

        return StatisticsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .newUsersToday(newUsersToday)
                .totalPosts(totalPosts)
                .publishedPosts(publishedPosts)
                .pendingPosts(pendingPosts)
                .rejectedPosts(rejectedPosts)
                .totalLikes(totalLikes)
                .totalFavorites(totalFavorites)
                .totalComments(totalComments)
                .totalViews(totalViews)
                .build();
    }
}