package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.AppealHandleRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.dto.TagStatistic;
import com.cosforum.entity.Appeal;
import com.cosforum.entity.Comment;
import com.cosforum.entity.Post;
import com.cosforum.entity.PostLike;
import com.cosforum.entity.PostTag;
import com.cosforum.entity.Punish;
import com.cosforum.entity.Tag;
import com.cosforum.entity.User;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.PostTagMapper;
import com.cosforum.mapper.PunishMapper;
import com.cosforum.mapper.TagMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AdminService;
import com.cosforum.service.PostService;
import com.cosforum.util.OpLogUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final PostMapper postMapper;
    private final PostService postService;
    private final UserMapper userMapper;
    private final PostLikeMapper postLikeMapper;
    private final FavoriteItemMapper favoriteItemMapper;
    private final CommentMapper commentMapper;
    private final PunishMapper punishMapper;
    private final AppealMapper appealMapper;
    private final TagMapper tagMapper;
    private final PostTagMapper postTagMapper;
    private final OpLogUtil opLogUtil;

    public AdminServiceImpl(
            PostMapper postMapper,
            PostService postService,
            UserMapper userMapper,
            PostLikeMapper postLikeMapper,
            FavoriteItemMapper favoriteItemMapper,
            CommentMapper commentMapper,
            PunishMapper punishMapper,
            AppealMapper appealMapper,
            TagMapper tagMapper,
            PostTagMapper postTagMapper,
            OpLogUtil opLogUtil) {
        this.postMapper = postMapper;
        this.postService = postService;
        this.userMapper = userMapper;
        this.postLikeMapper = postLikeMapper;
        this.favoriteItemMapper = favoriteItemMapper;
        this.commentMapper = commentMapper;
        this.punishMapper = punishMapper;
        this.appealMapper = appealMapper;
        this.tagMapper = tagMapper;
        this.postTagMapper = postTagMapper;
        this.opLogUtil = opLogUtil;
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

        // 删除所有未结束的封禁记录
        List<Punish> activePunishes = punishMapper.selectList(
                new LambdaQueryWrapper<Punish>()
                        .eq(Punish::getUserId, userId)
                        .eq(Punish::getType, "ban")
                        .and(w -> w.isNull(Punish::getEndAt)
                                .or().gt(Punish::getEndAt, LocalDateTime.now())));
        if (!activePunishes.isEmpty()) {
            for (Punish punish : activePunishes) {
                punish.setEndAt(LocalDateTime.now());
                punishMapper.updateById(punish);
            }
        }

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        opLogUtil.log(null, "user:unban", detail);
    }

    @Override
    @Transactional
    public void warnUser(Long userId, String reason, Long operatorId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 创建警告记录
        Punish punish = new Punish();
        punish.setUserId(userId);
        punish.setType("warn");
        punish.setReason(reason);
        punish.setOperatorId(operatorId);
        punish.setStartAt(LocalDateTime.now());
        punish.setEndAt(null); // 警告无期限
        punishMapper.insert(punish);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        detail.put("reason", reason);
        opLogUtil.log(operatorId, "user:warn", detail);
    }

    @Override
    @Transactional
    public void muteUser(Long userId, String reason, LocalDateTime endAt, Long operatorId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 创建禁言记录
        Punish punish = new Punish();
        punish.setUserId(userId);
        punish.setType("mute");
        punish.setReason(reason);
        punish.setOperatorId(operatorId);
        punish.setStartAt(LocalDateTime.now());
        punish.setEndAt(endAt);
        punishMapper.insert(punish);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        detail.put("reason", reason);
        detail.put("endAt", endAt);
        opLogUtil.log(operatorId, "user:mute", detail);
    }

    @Override
    @Transactional
    public void unmuteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 结束所有未结束的禁言记录
        List<Punish> activeMutes = punishMapper.selectList(
                new LambdaQueryWrapper<Punish>()
                        .eq(Punish::getUserId, userId)
                        .eq(Punish::getType, "mute")
                        .and(w -> w.isNull(Punish::getEndAt)
                                .or().gt(Punish::getEndAt, LocalDateTime.now())));
        if (!activeMutes.isEmpty()) {
            for (Punish punish : activeMutes) {
                punish.setEndAt(LocalDateTime.now());
                punishMapper.updateById(punish);
            }
        }

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        opLogUtil.log(null, "user:unmute", detail);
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

        // 热门标签统计（Top 10）
        List<Tag> hotTags = tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getHotScore)
                        .last("LIMIT 10"));
        
        List<TagStatistic> hotTagStatistics = hotTags.stream()
                .map(tag -> {
                    // 统计标签使用次数（通过post_tag表）
                    long usageCount = postTagMapper.selectCount(
                            new LambdaQueryWrapper<PostTag>()
                                    .eq(PostTag::getTagId, tag.getId()));
                    
                    return TagStatistic.builder()
                            .name(tag.getName())
                            .type(tag.getType())
                            .hotScore(tag.getHotScore())
                            .usageCount(usageCount)
                            .build();
                })
                .collect(Collectors.toList());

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
                .hotTags(hotTagStatistics)
                .build();
    }

    @Override
    public IPage<AppealResponse> getPendingAppeals(Integer page, Integer pageSize) {
        Page<Appeal> appealPage = new Page<>(page, pageSize);
        IPage<Appeal> appealIPage = appealMapper.selectPage(appealPage,
                new LambdaQueryWrapper<Appeal>()
                        .eq(Appeal::getStatus, 0) // 待处理
                        .orderByDesc(Appeal::getCreatedAt));

        return appealIPage.convert(appeal -> {
            User user = userMapper.selectById(appeal.getUserId());
            User handler = appeal.getHandlerId() != null ? userMapper.selectById(appeal.getHandlerId()) : null;
            
            return AppealResponse.builder()
                    .id(appeal.getId())
                    .userId(appeal.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .punishId(appeal.getPunishId())
                    .targetType(appeal.getTargetType())
                    .targetId(appeal.getTargetId())
                    .type(appeal.getType())
                    .reason(appeal.getReason())
                    .content(appeal.getContent())
                    .status(appeal.getStatus())
                    .handleReason(appeal.getHandleReason())
                    .handlerId(appeal.getHandlerId())
                    .handlerName(handler != null ? handler.getNickname() : null)
                    .handledAt(appeal.getHandledAt())
                    .createdAt(appeal.getCreatedAt())
                    .updatedAt(appeal.getUpdatedAt())
                    .build();
        });
    }

    @Override
    public IPage<AppealResponse> getAllAppeals(Integer page, Integer pageSize, Integer status) {
        Page<Appeal> appealPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Appeal> wrapper = new LambdaQueryWrapper<Appeal>()
                .orderByDesc(Appeal::getCreatedAt);
        
        if (status != null) {
            wrapper.eq(Appeal::getStatus, status);
        }
        
        IPage<Appeal> appealIPage = appealMapper.selectPage(appealPage, wrapper);

        return appealIPage.convert(appeal -> {
            User user = userMapper.selectById(appeal.getUserId());
            User handler = appeal.getHandlerId() != null ? userMapper.selectById(appeal.getHandlerId()) : null;
            
            return AppealResponse.builder()
                    .id(appeal.getId())
                    .userId(appeal.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .punishId(appeal.getPunishId())
                    .targetType(appeal.getTargetType())
                    .targetId(appeal.getTargetId())
                    .type(appeal.getType())
                    .reason(appeal.getReason())
                    .content(appeal.getContent())
                    .status(appeal.getStatus())
                    .handleReason(appeal.getHandleReason())
                    .handlerId(appeal.getHandlerId())
                    .handlerName(handler != null ? handler.getNickname() : null)
                    .handledAt(appeal.getHandledAt())
                    .createdAt(appeal.getCreatedAt())
                    .updatedAt(appeal.getUpdatedAt())
                    .build();
        });
    }

    @Override
    @Transactional
    public void handleAppeal(Long appealId, AppealHandleRequest request, Long handlerId) {
        Appeal appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        if (appeal.getStatus() != 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "该申诉已处理，无法重复处理");
        }

        if (request.getStatus() != 1 && request.getStatus() != 2) {
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }

        // 更新申诉状态
        appeal.setStatus(request.getStatus());
        appeal.setHandleReason(request.getHandleReason());
        appeal.setHandlerId(handlerId);
        appeal.setHandledAt(LocalDateTime.now());
        appealMapper.updateById(appeal);

        // 如果申诉通过，根据申诉类型处理
        if (request.getStatus() == 1) {
            if ("punish".equals(appeal.getTargetType()) && appeal.getPunishId() != null) {
                // 申诉处罚：撤销处罚
                Punish punish = punishMapper.selectById(appeal.getPunishId());
                if (punish != null) {
                    // 如果处罚未结束，提前结束
                    if (punish.getEndAt() == null || punish.getEndAt().isAfter(LocalDateTime.now())) {
                        punish.setEndAt(LocalDateTime.now());
                        punishMapper.updateById(punish);
                    }

                    // 如果是封禁，恢复用户状态
                    if ("ban".equals(punish.getType())) {
                        User user = userMapper.selectById(punish.getUserId());
                        if (user != null && user.getStatus() == 1) {
                            user.setStatus(0);
                            userMapper.updateById(user);
                        }
                    }
                }
            }
        }

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("appealId", appealId);
        detail.put("status", request.getStatus());
        detail.put("handleReason", request.getHandleReason());
        opLogUtil.log(handlerId, "appeal:handle", detail);
    }
}