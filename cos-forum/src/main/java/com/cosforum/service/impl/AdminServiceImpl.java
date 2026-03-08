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
import com.cosforum.entity.*;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.OpLogMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.PostTagMapper;
import com.cosforum.mapper.PunishMapper;
import com.cosforum.mapper.TagMapper;
import com.cosforum.mapper.TopicPostMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AdminService;
import com.cosforum.service.PostService;
import com.cosforum.service.RoleService;
import com.cosforum.mapper.ReportMapper;
import com.cosforum.util.OpLogUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final TopicPostMapper topicPostMapper;
    private final OpLogUtil opLogUtil;
    private final RoleService roleService;
    private final OpLogMapper opLogMapper;
    private final ReportMapper reportMapper;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final com.cosforum.service.NotifyService notifyService;
    private final com.cosforum.mapper.RoleMapper roleMapper;
    private final com.cosforum.mapper.UserRoleMapper userRoleMapper;

    @org.springframework.beans.factory.annotation.Value("${file.upload.path:./uploads}")
    private String uploadPath;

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
            TopicPostMapper topicPostMapper,
            OpLogUtil opLogUtil,
            RoleService roleService,
            OpLogMapper opLogMapper,
            ReportMapper reportMapper,
            ObjectMapper objectMapper,
            com.cosforum.service.NotifyService notifyService,
            com.cosforum.mapper.RoleMapper roleMapper,
            com.cosforum.mapper.UserRoleMapper userRoleMapper) {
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
        this.topicPostMapper = topicPostMapper;
        this.opLogUtil = opLogUtil;
        this.roleService = roleService;
        this.opLogMapper = opLogMapper;
        this.reportMapper = reportMapper;
        this.objectMapper = objectMapper;
        this.notifyService = notifyService;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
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
    @Transactional
    public void batchAuditPosts(com.cosforum.dto.BatchPostAuditRequest request) {
        if (request.getPostIds() == null || request.getPostIds().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "作品ID列表不能为空");
        }

        if (request.getAuditStatus() != 1 && request.getAuditStatus() != 2) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "审核状态无效");
        }

        // 如果是驳回，必须提供驳回原因
        if (request.getAuditStatus() == 2 && (request.getAuditReason() == null || request.getAuditReason().trim().isEmpty())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "驳回时必须提供驳回原因");
        }

        // 批量处理每个作品
        for (Long postId : request.getPostIds()) {
            Post post = postMapper.selectById(postId);
            if (post == null) {
                continue; // 跳过不存在的作品
            }

            post.setAuditStatus(request.getAuditStatus());
            if (request.getAuditStatus() == 2 && request.getAuditReason() != null) {
                post.setAuditReason(request.getAuditReason().trim());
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
        // 直接查询，不设置status限制，让queryPosts方法处理
        // 但我们需要查询所有已通过审核的作品（包括正常和下架的）
        PostQueryRequest publishedRequest = new PostQueryRequest();
        publishedRequest.setPage(request.getPage());
        publishedRequest.setPageSize(request.getPageSize());
        publishedRequest.setAuditStatus(1); // 已通过审核
        // 不设置status，这样queryPosts会默认查询status=0，我们需要修改查询逻辑
        // 或者使用自定义查询
        if (request.getKeyword() != null) {
            publishedRequest.setKeyword(request.getKeyword());
        }
        if (request.getAuthorId() != null) {
            publishedRequest.setAuthorId(request.getAuthorId());
        }
        
        // 由于queryPosts默认只查询status=0，我们需要自定义查询
        // 查询已通过审核且状态为正常或下架的作品（status=0或1，排除草稿status=2）
        Page<Post> page = new Page<>(publishedRequest.getPage(), publishedRequest.getPageSize());
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getAuditStatus, 1) // 已通过审核
                .in(Post::getStatus, 0, 1); // 正常或下架（排除草稿）
        
        // 关键词搜索（标题和内容）
        if (publishedRequest.getKeyword() != null && !publishedRequest.getKeyword().trim().isEmpty()) {
            String keyword = publishedRequest.getKeyword().trim();
            wrapper.and(w -> w.like(Post::getTitle, keyword)
                    .or().like(Post::getContent, keyword));
        }
        
        // 作者筛选
        if (publishedRequest.getAuthorId() != null) {
            wrapper.eq(Post::getAuthorId, publishedRequest.getAuthorId());
        }
        
        wrapper.orderByDesc(Post::getCreatedAt);
        
        IPage<Post> postPage = postMapper.selectPage(page, wrapper);
        
        // 转换为响应对象
        return postPage.convert(post -> {
            User author = userMapper.selectById(post.getAuthorId());
            return PostResponse.builder()
                    .id(post.getId())
                    .title(post.getTitle())
                    .content(post.getContent())
                    .section(post.getSection())
                    .authorId(post.getAuthorId())
                    .authorName(author != null ? author.getUsername() : null)
                    .authorNickname(author != null ? author.getNickname() : null)
                    .authorAvatar(author != null ? author.getAvatar() : null)
                    .viewCount(post.getViewCount())
                    .likeCount(post.getLikeCount())
                    .favCount(post.getFavCount())
                    .commentCount(post.getCommentCount())
                    .status(post.getStatus())
                    .auditStatus(post.getAuditStatus())
                    .createdAt(post.getCreatedAt())
                    .updatedAt(post.getUpdatedAt())
                    .build();
        });
    }

    @Override
    @Transactional
    public void takeDownPost(Long postId, String reason) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        
        // 下架作品：只修改status，保持auditStatus为通过（可恢复）
        post.setStatus(1); // 标记为下架
        // 保持 auditStatus 不变（如果原来是1通过，保持为1，这样以后可以恢复）
        String finalReason = reason != null && !reason.trim().isEmpty() ? reason : "违规内容";
        post.setAuditReason(finalReason);
        postMapper.updateById(post);
        
        // 发送通知给作者
        String notifyContent = String.format("您的作品《%s》已被下架，原因：%s", post.getTitle(), finalReason);
        notifyService.sendNotify(post.getAuthorId(), "post_take_down", postId, notifyContent);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("reason", reason);
        opLogUtil.log(null, "admin:take_down_post", detail);
    }

    @Override
    @Transactional
    public void restorePost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        
        // 恢复作品：将status设置为0（正常状态），并重置审核状态为通过
        post.setStatus(0);
        post.setAuditStatus(1); // 设置为审核通过
        // 清空下架原因
        post.setAuditReason(null);
        postMapper.updateById(post);
        
        // 发送通知给作者
        String notifyContent = String.format("您的作品《%s》已恢复上架", post.getTitle());
        notifyService.sendNotify(post.getAuthorId(), "post_restore", postId, notifyContent);
        
        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        opLogUtil.log(null, "admin:restore_post", detail);
    }

    @Override
    @Transactional
    public void deleteViolationPost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 保存作品信息用于发送通知（在删除前）
        Long authorId = post.getAuthorId();
        String postTitle = post.getTitle();

        // 物理删除：删除所有关联数据
        // 1. 删除关联的标签
        postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId));
        
        // 2. 删除关联的点赞
        postLikeMapper.delete(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, postId));
        
        // 3. 删除关联的收藏
        favoriteItemMapper.delete(new LambdaQueryWrapper<FavoriteItem>().eq(FavoriteItem::getPostId, postId));
        
        // 4. 删除关联的话题
        topicPostMapper.delete(new LambdaQueryWrapper<TopicPost>().eq(TopicPost::getPostId, postId));
        
        // 5. 删除关联的评论（物理删除）
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getPostId, postId));
        
        // 6. 删除上传的图片文件
        deletePostImages(post);
        
        // 7. 物理删除作品记录（绕过逻辑删除）
        postMapper.physicalDeleteById(postId);

        // 发送通知给作者（在删除后，因为post已经被删除）
        String notifyContent = String.format("您的作品《%s》因违规内容已被删除", postTitle);
        notifyService.sendNotify(authorId, "post_delete", postId, notifyContent);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("postId", postId);
        detail.put("reason", "违规内容，已物理删除");
        opLogUtil.log(null, "admin:delete_violation_post", detail);
    }

    /**
     * 删除作品关联的图片文件
     */
    private void deletePostImages(Post post) {
        try {
            java.nio.file.Path uploadDir = java.nio.file.Paths.get(uploadPath).toAbsolutePath().normalize();
            
            // 删除作品图片
            if (org.springframework.util.StringUtils.hasText(post.getImages())) {
                try {
                    List<String> imageUrls = objectMapper.readValue(post.getImages(), new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
                    for (String imageUrl : imageUrls) {
                        deleteImageFile(imageUrl, uploadDir);
                    }
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(AdminServiceImpl.class)
                            .warn("解析作品图片列表失败: {}", post.getImages(), e);
                }
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AdminServiceImpl.class)
                    .warn("删除作品图片文件时发生错误: postId={}", post.getId(), e);
        }
    }
    
    /**
     * 删除单个图片文件
     */
    private void deleteImageFile(String imageUrl, java.nio.file.Path uploadDir) {
        try {
            if (imageUrl == null || imageUrl.isEmpty()) {
                return;
            }
            
            // 从URL中提取文件名
            // URL格式: http://localhost:8080/uploads/filename.jpg 或 /uploads/filename.jpg
            String filename = imageUrl;
            if (imageUrl.contains("/")) {
                filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            }
            
            // 构建文件路径
            java.nio.file.Path filePath = uploadDir.resolve(filename);
            
            // 检查文件是否存在并删除
            if (java.nio.file.Files.exists(filePath)) {
                java.nio.file.Files.delete(filePath);
                org.slf4j.LoggerFactory.getLogger(AdminServiceImpl.class)
                        .info("成功删除图片文件: {}", filePath);
            } else {
                org.slf4j.LoggerFactory.getLogger(AdminServiceImpl.class)
                        .warn("图片文件不存在，跳过删除: {}", filePath);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AdminServiceImpl.class)
                    .warn("删除图片文件失败: {}", imageUrl, e);
        }
    }

    @Override
    @Transactional
    public void banUser(Long userId, String reason, Long operatorId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        user.setStatus(1); // 1表示封禁
        userMapper.updateById(user);

        // 创建封禁记录
        Punish punish = new Punish();
        punish.setUserId(userId);
        punish.setType("ban");
        String finalReason = reason != null && !reason.trim().isEmpty() ? reason : "违反社区规范";
        punish.setReason(finalReason);
        punish.setOperatorId(operatorId);
        punish.setStartAt(LocalDateTime.now());
        punish.setEndAt(null); // 永久封禁
        punishMapper.insert(punish);

        // 发送通知给用户
        String notifyContent = String.format("您的账号已被封禁，原因：%s。如有异议，可提交申诉", finalReason);
        notifyService.sendNotify(userId, "user_ban", punish.getId(), notifyContent);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        detail.put("reason", reason);
        opLogUtil.log(operatorId, "user:ban", detail);
    }

    @Override
    @Transactional
    public void unbanUser(Long userId, Long operatorId) {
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

        // 自动处理所有未处理的账号申诉（type=account, status=0）
        List<Appeal> pendingAccountAppeals = appealMapper.selectList(
                new LambdaQueryWrapper<Appeal>()
                        .eq(Appeal::getUserId, userId)
                        .eq(Appeal::getType, "account")
                        .eq(Appeal::getStatus, 0)
        );
        if (!pendingAccountAppeals.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (Appeal appeal : pendingAccountAppeals) {
                appeal.setStatus(1); // 通过
                appeal.setHandleReason("已在用户管理中执行解封");
                appeal.setHandlerId(operatorId);
                appeal.setHandledAt(now);
                appealMapper.updateById(appeal);
            }
            // 发送通知给用户（去重后仅发送一次）
            String notifyContent = "您的账号申诉已通过，账号已解封，可以正常使用";
            notifyService.sendNotify(userId, "appeal_approve", pendingAccountAppeals.get(0).getId(), notifyContent);
        }

        // 发送通知给用户
        String notifyContent = "您的账号已解封，可以正常使用";
        notifyService.sendNotify(userId, "user_unban", null, notifyContent);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        opLogUtil.log(operatorId, "user:unban", detail);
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
        String finalReason = reason != null && !reason.trim().isEmpty() ? reason : "违反社区规范";
        punish.setReason(finalReason);
        punish.setOperatorId(operatorId);
        punish.setStartAt(LocalDateTime.now());
        punish.setEndAt(null); // 警告无期限
        punishMapper.insert(punish);

        // 发送通知给用户
        String notifyContent = String.format("您收到了管理员警告，原因：%s", finalReason);
        notifyService.sendNotify(userId, "user_warn", punish.getId(), notifyContent);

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
        String finalReason = reason != null && !reason.trim().isEmpty() ? reason : "违反社区规范";
        punish.setReason(finalReason);
        punish.setOperatorId(operatorId);
        punish.setStartAt(LocalDateTime.now());
        punish.setEndAt(endAt);
        punishMapper.insert(punish);

        // 发送通知给用户
        String muteDuration = endAt != null 
                ? String.format("，禁言至 %s", endAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                : "，永久禁言";
        String notifyContent = String.format("您已被管理员禁言，原因：%s%s", finalReason, muteDuration);
        notifyService.sendNotify(userId, "user_mute", punish.getId(), notifyContent);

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

        // 发送通知给用户
        String notifyContent = "您的禁言已被解除，可以正常发言了";
        notifyService.sendNotify(userId, "user_unmute", null, notifyContent);

        // 记录操作日志
        Map<String, Object> detail = new HashMap<>();
        detail.put("userId", userId);
        opLogUtil.log(null, "user:unmute", detail);
    }

    @Override
    public StatisticsResponse getStatistics() {
        return getStatistics(null, null);
    }

    @Override
    public StatisticsResponse getStatistics(Integer days, String section) {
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

        // 热门标签统计（Top 10）- 基于真实数据：聚合热度分
        List<TagStatistic> hotTagStatistics = new ArrayList<>();
        
        // 使用支持筛选和权重的方法
        List<Map<String, Object>> stats = postTagMapper.selectWeightedHotTags(days, section, 10);
        
        if (stats != null) {
            for (Map<String, Object> map : stats) {
                String name = (String) map.get("name");
                String type = (String) map.get("type");
                Long usageCount = ((Number) map.get("usage_count")).longValue();
                
                // total_hot_score
                Object totalHotScoreObj = map.get("total_hot_score");
                Long totalHotScore = totalHotScoreObj != null ? ((Number) totalHotScoreObj).longValue() : 0L;
                
                // weighted_score
                Object weightedScoreObj = map.get("weighted_score");
                Long weightedScore = weightedScoreObj != null ? ((Number) weightedScoreObj).longValue() : totalHotScore;
                
                hotTagStatistics.add(TagStatistic.builder()
                        .name(name)
                        .type(type)
                        .hotScore(weightedScore)
                        .usageCount(usageCount)
                        .build());
            }
        }
        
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
            
            String punishType = null;
            if ("punish".equals(appeal.getType()) && appeal.getPunishId() != null) {
                Punish punish = punishMapper.selectById(appeal.getPunishId());
                if (punish != null) {
                    punishType = punish.getType();
                }
            }
            
            return AppealResponse.builder()
                    .id(appeal.getId())
                    .userId(appeal.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .avatar(user != null ? user.getAvatar() : null)
                    .punishId(appeal.getPunishId())
                    .targetId(appeal.getTargetId())
                    .type(appeal.getType())
                    .punishType(punishType)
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
            
            String punishType = null;
            if ("punish".equals(appeal.getType()) && appeal.getPunishId() != null) {
                Punish punish = punishMapper.selectById(appeal.getPunishId());
                if (punish != null) {
                    punishType = punish.getType();
                }
            }
            
            return AppealResponse.builder()
                    .id(appeal.getId())
                    .userId(appeal.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .avatar(user != null ? user.getAvatar() : null)
                    .punishId(appeal.getPunishId())
                    .targetId(appeal.getTargetId())
                    .type(appeal.getType())
                    .punishType(punishType)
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
            if ("punish".equals(appeal.getType()) && appeal.getPunishId() != null) {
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
                            
                            // 发送通知给用户
                            String notifyContent = "您的账号申诉已通过，账号已解封，可以正常使用";
                            notifyService.sendNotify(user.getId(), "appeal_approve", appealId, notifyContent);
                        }
                    }
                }
            } else if ("account".equals(appeal.getType())) {
                // 账号申诉：直接解封账号
                User user = userMapper.selectById(appeal.getUserId());
                if (user != null && user.getStatus() == 1) {
                    user.setStatus(0);
                    userMapper.updateById(user);
                    
                    // 结束所有未结束的封禁记录
                    List<Punish> activePunishes = punishMapper.selectList(
                            new LambdaQueryWrapper<Punish>()
                                    .eq(Punish::getUserId, user.getId())
                                    .eq(Punish::getType, "ban")
                                    .and(w -> w.isNull(Punish::getEndAt)
                                            .or().gt(Punish::getEndAt, LocalDateTime.now())));
                    if (!activePunishes.isEmpty()) {
                        for (Punish punish : activePunishes) {
                            punish.setEndAt(LocalDateTime.now());
                            punishMapper.updateById(punish);
                        }
                    }
                    
                    // 发送通知给用户
                    String notifyContent = "您的账号申诉已通过，账号已解封，可以正常使用";
                    notifyService.sendNotify(user.getId(), "appeal_approve", appealId, notifyContent);
                }
            } else if ("post".equals(appeal.getType()) && appeal.getTargetId() != null) {
                // 作品申诉通过：恢复作品状态
                Post post = postMapper.selectById(appeal.getTargetId());
                if (post != null) {
                    // 无论是因为下架(status=1)还是因为审核未通过/举报隐藏(auditStatus!=1)，都统一恢复
                    post.setStatus(0); // 正常上架
                    post.setAuditStatus(1); // 审核通过
                    post.setAuditReason(null); // 清空原因
                    postMapper.updateById(post);
                    
                    // 核心修复：申诉通过后，自动处理掉相关的举报记录
                    Report updateReport = new Report();
                    updateReport.setStatus(1); // 标记为已处理
                    reportMapper.update(updateReport, new LambdaQueryWrapper<Report>()
                            .eq(Report::getTargetType, "POST")
                            .eq(Report::getTargetId, post.getId())
                            .eq(Report::getStatus, 0)); // 仅处理待处理的
                    
                    String notifyContent = "您的作品申诉已通过，内容已恢复显示";
                    notifyService.sendNotify(appeal.getUserId(), "appeal_approve", appealId, notifyContent);
                }
            } else if ("comment".equals(appeal.getType()) && appeal.getTargetId() != null) {
                // 评论申诉通过：恢复评论显示
                Comment comment = commentMapper.selectById(appeal.getTargetId());
                if (comment != null) {
                    comment.setStatus(0); // 恢复正常
                    commentMapper.updateById(comment);
                    
                    // 核心修复：申诉通过后，自动处理掉相关的举报记录
                    Report updateReport = new Report();
                    updateReport.setStatus(1); // 标记为已处理
                    reportMapper.update(updateReport, new LambdaQueryWrapper<Report>()
                            .eq(Report::getTargetType, "COMMENT")
                            .eq(Report::getTargetId, comment.getId())
                            .eq(Report::getStatus, 0));
                    
                    String notifyContent = "您的评论申诉已通过，内容已恢复显示";
                    notifyService.sendNotify(appeal.getUserId(), "appeal_approve", appealId, notifyContent);
                }
            }
        } else if (request.getStatus() == 2) {
            // 申诉被驳回，发送通知
            String notifyContent = String.format("您的申诉已被驳回，原因：%s", 
                    request.getHandleReason() != null ? request.getHandleReason() : "不符合解封条件");
            notifyService.sendNotify(appeal.getUserId(), "appeal_reject", appealId, notifyContent);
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
        
        // 1. 获取管理员角色的 ID (code 为 'ADMIN')
        Role adminRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, "ADMIN"));
        List<Long> adminUserIds = new ArrayList<>();
        if (adminRole != null) {
            // 2. 找出所有具有该角色 ID 的用户 ID
            adminUserIds = userRoleMapper.selectList(
                    new LambdaQueryWrapper<UserRole>()
                            .eq(UserRole::getRoleId, adminRole.getId()))
                    .stream()
                    .map(UserRole::getUserId)
                    .collect(Collectors.toList());
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt);
        
        // 3. 排除管理员用户
        if (!adminUserIds.isEmpty()) {
            wrapper.notIn(User::getId, adminUserIds);
        }
        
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
                            .warnCountTotal(Math.toIntExact(punishMapper.selectCount(
                                    new LambdaQueryWrapper<Punish>()
                                            .eq(Punish::getUserId, user.getId())
                                            .eq(Punish::getType, "warn"))))
                            .muteCountTotal(Math.toIntExact(punishMapper.selectCount(
                                    new LambdaQueryWrapper<Punish>()
                                            .eq(Punish::getUserId, user.getId())
                                            .eq(Punish::getType, "mute"))))
                            .banCountTotal(Math.toIntExact(punishMapper.selectCount(
                                    new LambdaQueryWrapper<Punish>()
                                            .eq(Punish::getUserId, user.getId())
                                            .eq(Punish::getType, "ban"))))
                            .warnCountActive(Math.toIntExact(punishMapper.selectCount(
                                    new LambdaQueryWrapper<Punish>()
                                            .eq(Punish::getUserId, user.getId())
                                            .eq(Punish::getType, "warn")
                                            .and(w -> w.isNull(Punish::getEndAt)
                                                    .or().gt(Punish::getEndAt, LocalDateTime.now()))
                            )))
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
            Map<String, Object> detailMap = null;
            if (log.getDetail() != null && !log.getDetail().trim().isEmpty()) {
                try {
                    detailMap = objectMapper.readValue(log.getDetail(), 
                            new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
                } catch (Exception e) {
                }
            }
            Long targetUserId = null;
            Long targetPostId = null;
            Long targetAppealId = null;
            String targetUserName = null;
            String targetUserNickname = null;
            String targetPostTitle = null;
            if (detailMap != null) {
                Object u = detailMap.get("userId");
                Object p = detailMap.get("postId");
                Object a = detailMap.get("appealId");
                try { if (u != null) targetUserId = Long.valueOf(String.valueOf(u)); } catch (Exception ignored) {}
                try { if (p != null) targetPostId = Long.valueOf(String.valueOf(p)); } catch (Exception ignored) {}
                try { if (a != null) targetAppealId = Long.valueOf(String.valueOf(a)); } catch (Exception ignored) {}
            }
            if (targetUserId != null) {
                User tu = userMapper.selectById(targetUserId);
                if (tu != null) {
                    targetUserName = tu.getUsername();
                    targetUserNickname = tu.getNickname();
                }
            }
            if (targetPostId != null) {
                Post tp = postMapper.selectById(targetPostId);
                if (tp != null) {
                    targetPostTitle = tp.getTitle();
                }
            }
            return OpLogResponse.builder()
                    .id(log.getId())
                    .userId(log.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .avatar(user != null ? user.getAvatar() : null)
                    .action(log.getAction())
                    .ip(log.getIp())
                    .ua(log.getUa())
                    .detail(detailMap)
                    .createdAt(log.getCreatedAt())
                    .targetUserId(targetUserId)
                    .targetUserName(targetUserName)
                    .targetUserNickname(targetUserNickname)
                    .targetPostId(targetPostId)
                    .targetPostTitle(targetPostTitle)
                    .targetAppealId(targetAppealId)
                    .build();
        });
    }
}
