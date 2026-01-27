package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.AppealHandleRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.dto.OpLogResponse;
import com.cosforum.dto.PostAuditRequest;
import com.cosforum.dto.PostQueryRequest;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PunishResponse;
import com.cosforum.dto.StatisticsResponse;
import com.cosforum.dto.TagStatistic;
import com.cosforum.dto.UserResponse;
import com.cosforum.entity.Appeal;
import com.cosforum.entity.Comment;
import com.cosforum.entity.OpLog;
import com.cosforum.entity.Post;
import com.cosforum.entity.PostLike;
import com.cosforum.entity.PostTag;
import com.cosforum.entity.Punish;
import com.cosforum.entity.Tag;
import com.cosforum.entity.User;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.OpLogMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.PostTagMapper;
import com.cosforum.mapper.PunishMapper;
import com.cosforum.mapper.TagMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AdminService;
import com.cosforum.service.PostService;
import com.cosforum.service.RoleService;
import com.cosforum.util.OpLogUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final RoleService roleService;
    private final OpLogMapper opLogMapper;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final com.cosforum.service.NotifyService notifyService;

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
            OpLogUtil opLogUtil,
            RoleService roleService,
            OpLogMapper opLogMapper,
            ObjectMapper objectMapper,
            com.cosforum.service.NotifyService notifyService) {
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
        this.roleService = roleService;
        this.opLogMapper = opLogMapper;
        this.objectMapper = objectMapper;
        this.notifyService = notifyService;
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

        // 发送通知给作者
        String notifyContent;
        if (request.getAuditStatus() == 1) {
            // 审核通过
            notifyContent = String.format("您的作品《%s》已通过审核", post.getTitle());
            notifyService.sendNotify(post.getAuthorId(), "post_audit_pass", postId, notifyContent);
        } else if (request.getAuditStatus() == 2) {
            // 审核驳回
            String reason = request.getAuditReason() != null ? request.getAuditReason() : "不符合社区规范";
            notifyContent = String.format("您的作品《%s》审核未通过，原因：%s", post.getTitle(), reason);
            notifyService.sendNotify(post.getAuthorId(), "post_audit_reject", postId, notifyContent);
        }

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
    public IPage<PostResponse> getPublishedPosts(PostQueryRequest request) {
        PostQueryRequest publishedRequest = new PostQueryRequest();
        publishedRequest.setPage(request.getPage());
        publishedRequest.setPageSize(request.getPageSize());
        publishedRequest.setAuditStatus(1); // 已通过审核
        publishedRequest.setStatus(0); // 正常状态（未下架）
        if (request.getKeyword() != null) {
            publishedRequest.setKeyword(request.getKeyword());
        }
        if (request.getAuthorId() != null) {
            publishedRequest.setAuthorId(request.getAuthorId());
        }
        return postService.queryPosts(publishedRequest, null);
    }

    @Override
    @Transactional
    public void takeDownPost(Long postId, String reason) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        
        post.setStatus(1); // 标记为下架
        if (reason != null && !reason.trim().isEmpty()) {
            post.setAuditReason(reason);
        }
        postMapper.updateById(post);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("reason", reason);
        opLogUtil.log(null, "admin:take_down_post", detail);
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
        Page<Tag> tagPage = new Page<>(1, 10);
        IPage<Tag> hotTagsPage = tagMapper.selectPage(tagPage, 
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getHotScore));
        List<Tag> hotTags = hotTagsPage.getRecords();
        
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

    @Override
    public IPage<UserResponse> getUserList(Integer page, Integer pageSize, String keyword) {
        Page<User> userPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword));
        }
        
        IPage<User> userIPage = userMapper.selectPage(userPage, wrapper);
        
        return userIPage.convert(user -> {
            // 加载用户角色
            List<String> roles = roleService.getUserRoleCodes(user.getId());
            
            // 加载当前有效的处罚记录
            List<Punish> activePunishes = punishMapper.selectList(
                    new LambdaQueryWrapper<Punish>()
                            .eq(Punish::getUserId, user.getId())
                            .and(w -> w.isNull(Punish::getEndAt)
                                    .or().gt(Punish::getEndAt, LocalDateTime.now()))
                            .orderByDesc(Punish::getCreatedAt));
            
            List<PunishResponse> punishResponses = activePunishes.stream()
                    .map(punish -> {
                        User operator = punish.getOperatorId() != null 
                                ? userMapper.selectById(punish.getOperatorId()) : null;
                        return PunishResponse.builder()
                                .id(punish.getId())
                                .userId(punish.getUserId())
                                .type(punish.getType())
                                .reason(punish.getReason())
                                .operatorId(punish.getOperatorId())
                                .operatorName(operator != null ? operator.getNickname() : null)
                                .startAt(punish.getStartAt())
                                .endAt(punish.getEndAt())
                                .createdAt(punish.getCreatedAt())
                                .build();
                    })
                    .collect(Collectors.toList());
            
            return UserResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .nickname(user.getNickname())
                    .avatar(user.getAvatar())
                    .intro(user.getIntro())
                    .gender(user.getGender())
                    .birthday(user.getBirthday())
                    .status(user.getStatus())
                    .lastLoginAt(user.getLastLoginAt())
                    .createdAt(user.getCreatedAt())
                    .roles(roles)
                    .activePunishes(punishResponses)
                    .build();
        });
    }

    @Override
    public IPage<OpLogResponse> getOpLogs(Integer page, Integer pageSize, Long userId, String action) {
        Page<OpLog> logPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<OpLog> wrapper = new LambdaQueryWrapper<OpLog>()
                .orderByDesc(OpLog::getCreatedAt);
        
        if (userId != null) {
            wrapper.eq(OpLog::getUserId, userId);
        }
        
        if (action != null && !action.trim().isEmpty()) {
            wrapper.like(OpLog::getAction, action);
        }
        
        IPage<OpLog> logIPage = opLogMapper.selectPage(logPage, wrapper);
        
        return logIPage.convert(log -> {
            User user = log.getUserId() != null ? userMapper.selectById(log.getUserId()) : null;
            
            // 解析detail JSON
            Map<String, Object> detailMap = null;
            if (log.getDetail() != null && !log.getDetail().trim().isEmpty()) {
                try {
                    detailMap = objectMapper.readValue(log.getDetail(), 
                            new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
                } catch (Exception e) {
                    // 忽略解析错误
                }
            }
            
            return OpLogResponse.builder()
                    .id(log.getId())
                    .userId(log.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .action(log.getAction())
                    .ip(log.getIp())
                    .ua(log.getUa())
                    .detail(detailMap)
                    .createdAt(log.getCreatedAt())
                    .build();
        });
    }
}