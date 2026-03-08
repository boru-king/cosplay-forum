package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.*;
import com.cosforum.entity.*;
import com.cosforum.mapper.*;
import com.cosforum.service.PostService;
import com.cosforum.service.TagService;
import com.cosforum.service.TopicService;
import com.cosforum.service.RoleService;
import com.cosforum.util.ImageWatermarkUtil;
import com.cosforum.util.SensitiveWordFilter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final UserMapper userMapper;
    private final TagService tagService;
    private final TagMapper tagMapper;
    private final PostTagMapper postTagMapper;
    private final PostLikeMapper postLikeMapper;
    private final FavoriteItemMapper favoriteItemMapper;
    private final TopicService topicService;
    private final TopicPostMapper topicPostMapper;
    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final ObjectMapper objectMapper;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final ImageWatermarkUtil imageWatermarkUtil;
    private final PunishMapper punishMapper;
    private final RoleService roleService;
    private final UserFollowMapper userFollowMapper;

    @org.springframework.beans.factory.annotation.Value("${file.upload.path:./uploads}")
    private String uploadPath;

    public PostServiceImpl(UserMapper userMapper, TagService tagService,
                          TagMapper tagMapper, PostTagMapper postTagMapper, PostLikeMapper postLikeMapper,
                          FavoriteItemMapper favoriteItemMapper, TopicService topicService,
                          TopicPostMapper topicPostMapper, CommentMapper commentMapper,
                          PostMapper postMapper, ObjectMapper objectMapper,
                          SensitiveWordFilter sensitiveWordFilter, ImageWatermarkUtil imageWatermarkUtil,
                          PunishMapper punishMapper, RoleService roleService,
                          UserFollowMapper userFollowMapper) {
        this.userMapper = userMapper;
        this.tagService = tagService;
        this.tagMapper = tagMapper;
        this.postTagMapper = postTagMapper;
        this.postLikeMapper = postLikeMapper;
        this.favoriteItemMapper = favoriteItemMapper;
        this.topicService = topicService;
        this.topicPostMapper = topicPostMapper;
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
        this.objectMapper = objectMapper;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.imageWatermarkUtil = imageWatermarkUtil;
        this.punishMapper = punishMapper;
        this.roleService = roleService;
        this.userFollowMapper = userFollowMapper;
    }

    @Override
    @Transactional
    public Long createPost(Long authorId, PostCreateRequest request) {
        // 检查用户是否被禁言
        if (isUserMuted(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "您已被禁言，无法发布作品");
        }
        
        // 如果用户有草稿，更新草稿而不是创建新记录
        Post existingDraft = this.getOne(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, authorId)
                        .eq(Post::getStatus, 2)
                        .orderByDesc(Post::getUpdatedAt)
                        .last("LIMIT 1")
        );
        
        Post post;
        boolean isUpdate = false;
        
        if (existingDraft != null) {
            // 更新现有草稿，将其转换为正式作品
            post = existingDraft;
            isUpdate = true;
            // 删除旧的标签关联，稍后会重新关联
            postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, post.getId()));
            // 保留草稿的统计数据（如果草稿有统计数据，不应该重置）
            // 如果草稿的统计数据为null或0，则初始化为0
            if (post.getViewCount() == null) post.setViewCount(0L);
            if (post.getLikeCount() == null) post.setLikeCount(0L);
            if (post.getFavCount() == null) post.setFavCount(0L);
            if (post.getCommentCount() == null) post.setCommentCount(0L);
            if (post.getHotScore() == null) post.setHotScore(0L);
        } else {
            // 创建新作品
            post = new Post();
            post.setAuthorId(authorId);
            post.setViewCount(0L);
            post.setLikeCount(0L);
            post.setFavCount(0L);
            post.setCommentCount(0L);
            post.setHotScore(0L);
        }
        
        List<String> sensitiveWords = new ArrayList<>();
        if (StringUtils.hasText(request.getTitle())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getTitle()));
        }
        if (StringUtils.hasText(request.getContent())) {
            // 过滤掉图片标签 [img:...] 和格式化标签后再进行敏感词检测
            String contentCleaned = request.getContent()
                    .replaceAll("\\[img:.*?\\]", "")
                    .replaceAll("\\[/?(b|i|quote)\\]", "");
            if (StringUtils.hasText(contentCleaned)) {
                sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(contentCleaned));
            }
        }
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            for (String tagName : request.getTags()) {
                if (org.springframework.util.StringUtils.hasText(tagName)) {
                    sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(tagName));
                }
            }
        }
        
        if (!sensitiveWords.isEmpty()) {
            // 去重
            List<String> uniqueWords = sensitiveWords.stream().distinct().collect(Collectors.toList());
            // 记录命中
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            // 抛出异常
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(), "发布失败，包含违禁词：" + String.join(", ", uniqueWords));
        }
        
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setSection(request.getSection()); // 设置展区
        post.setWatermarkFlag(request.getWatermarkFlag() != null && request.getWatermarkFlag() ? 1 : 0);
        post.setStatus(request.getStatus() != null ? request.getStatus() : 0); // 发布时status=0（正常状态）
        boolean isAdmin = false;
        try {
            List<String> roleCodes = roleService.getUserRoleCodes(authorId);
            isAdmin = roleCodes != null && roleCodes.contains("ADMIN");
        } catch (Exception ignored) {}
        // 用户发布作品无需审核，直接通过（已有敏感词检测）
        post.setAuditStatus(1);

        // 处理图片列表
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            try {
                post.setImages(objectMapper.writeValueAsString(request.getImages()));
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
        }

        // 如果启用了水印保护，对已上传的图片添加水印
        if (request.getWatermarkFlag() != null && request.getWatermarkFlag()) {
            addWatermarkToImages(request.getImages(), authorId);
        }

        // 处理标签
        setPostTags(post, request.getTags());
        
        if (isUpdate) {
            // 更新现有草稿
            this.updateById(post);
        } else {
            // 创建新作品
            this.save(post);
        }
        
        // 关联标签
        linkTagsToPost(post.getId(), request.getTags());
        
        return post.getId();
    }

    @Override
    @Transactional
    public void updatePost(Long postId, Long authorId, PostUpdateRequest request) {
        // 检查用户是否被禁言
        if (isUserMuted(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "您已被禁言，无法修改作品");
        }
        
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (!post.getAuthorId().equals(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        List<String> sensitiveWords = new ArrayList<>();
        if (StringUtils.hasText(request.getTitle())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getTitle()));
        }
        if (request.getContent() != null && StringUtils.hasText(request.getContent())) {
            // 过滤掉图片标签 [img:...] 和格式化标签后再进行敏感词检测
            String contentCleaned = request.getContent()
                    .replaceAll("\\[img:.*?\\]", "")
                    .replaceAll("\\[/?(b|i|quote)\\]", "");
            if (StringUtils.hasText(contentCleaned)) {
                sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(contentCleaned));
            }
        }
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            for (String tagName : request.getTags()) {
                if (org.springframework.util.StringUtils.hasText(tagName)) {
                    sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(tagName));
                }
            }
        }

        if (!sensitiveWords.isEmpty()) {
            List<String> uniqueWords = sensitiveWords.stream().distinct().collect(Collectors.toList());
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(), "修改失败，包含违禁词：" + String.join(", ", uniqueWords));
        }

        if (StringUtils.hasText(request.getTitle())) {
            post.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getWatermarkFlag() != null) {
            post.setWatermarkFlag(request.getWatermarkFlag() ? 1 : 0);
        }
        if (request.getStatus() != null) {
            post.setStatus(request.getStatus());
        }
        if (request.getSection() != null) {
            post.setSection(request.getSection());
        }
        if (request.getImages() != null) {
            try {
                post.setImages(objectMapper.writeValueAsString(request.getImages()));
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
        }

        // 更新标签
        if (request.getTags() != null) {
            setPostTags(post, request.getTags());
            // 删除旧标签关联
            postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId));
            // 重新关联标签
            linkTagsToPost(postId, request.getTags());
        }

        this.updateById(post);
    }

    @Override
    @Transactional
    public void resubmitForAudit(Long postId, Long authorId) {
        // 检查用户是否被禁言
        if (isUserMuted(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "您已被禁言，无法重新提交审核");
        }
        
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (!post.getAuthorId().equals(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        // 重置审核状态为已通过（因为现在是自动过审）
        post.setAuditStatus(1);
        post.setAuditReason(null); // 清空驳回原因
        this.updateById(post);
    }

    @Override
    @Transactional
    public void deletePost(Long postId, Long authorId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        if (!post.getAuthorId().equals(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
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
    }
    
    /**
     * 删除作品关联的图片文件
     */
    private void deletePostImages(Post post) {
        try {
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            
            // 删除作品图片
            if (StringUtils.hasText(post.getImages())) {
                try {
                    List<String> imageUrls = objectMapper.readValue(post.getImages(), new TypeReference<List<String>>() {});
                    for (String imageUrl : imageUrls) {
                        deleteImageFile(imageUrl, uploadDir);
                    }
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                            .warn("解析作品图片列表失败: {}", post.getImages(), e);
                }
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                    .warn("删除作品图片文件时发生错误: postId={}", post.getId(), e);
        }
    }
    
    /**
     * 检查用户是否被禁言
     */
    private boolean isUserMuted(Long userId) {
        List<Punish> activeMutes = punishMapper.selectList(
                new LambdaQueryWrapper<Punish>()
                        .eq(Punish::getUserId, userId)
                        .eq(Punish::getType, "mute")
                        .and(w -> w.isNull(Punish::getEndAt)
                                .or().gt(Punish::getEndAt, LocalDateTime.now())));
        return !activeMutes.isEmpty();
    }

    /**
     * 删除单个图片文件
     */
    private void deleteImageFile(String imageUrl, Path uploadDir) {
        try {
            if (imageUrl == null || imageUrl.isEmpty()) {
                return;
            }
            
            // 从URL中提取 /uploads/ 相对路径，保留子目录
            String relativePath;
            int idx = imageUrl.indexOf("/uploads/");
            if (idx >= 0) {
                relativePath = imageUrl.substring(idx + "/uploads/".length());
            } else {
                relativePath = imageUrl.startsWith("/") ? imageUrl.substring(1) : imageUrl;
            }
            
            // 构建文件路径
            Path filePath = uploadDir.resolve(relativePath).normalize();
            
            // 检查文件是否存在并删除
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                        .info("成功删除图片文件: {}", filePath);
            } else {
                org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                        .warn("图片文件不存在，跳过删除: {}", filePath);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                    .warn("删除图片文件失败: {}", imageUrl, e);
        }
    }

    @Override
    public PostResponse getPostById(Long postId, Long currentUserId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        return buildPostResponse(post, currentUserId);
    }

    @Override
    public IPage<PostResponse> queryPosts(PostQueryRequest request, Long currentUserId) {
        Page<Post> page = new Page<>(request.getPage(), request.getPageSize());
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(Post::getTitle, request.getKeyword())
                    .or().like(Post::getContent, request.getKeyword()));
        }

        // 状态筛选
        if (request.getStatus() != null) {
            wrapper.eq(Post::getStatus, request.getStatus());
        } else {
            wrapper.eq(Post::getStatus, 0); // 默认只查正常状态
        }

        // 审核状态筛选
        if (request.getAuditStatus() != null) {
            wrapper.eq(Post::getAuditStatus, request.getAuditStatus());
        } else {
            // 默认只查已通过审核的作品
            // 但如果作者查询自己的作品，可以看到待审核的
            if (request.getAuthorId() != null && currentUserId != null && request.getAuthorId().equals(currentUserId)) {
                // 作者查看自己的作品，可以包括待审核的
                wrapper.in(Post::getAuditStatus, 0, 1); // 待审核和已通过
            } else {
                // 普通查询，只显示已通过审核的
                wrapper.eq(Post::getAuditStatus, 1);
            }
        }

        // 关注筛选
        if (Boolean.TRUE.equals(request.getOnlyFollowed())) {
            if (currentUserId == null) {
                // 未登录用户无法查看关注列表
                wrapper.eq(Post::getId, -1);
            } else {
                // 查询关注的用户ID列表
                List<UserFollow> follows = userFollowMapper.selectList(
                        new LambdaQueryWrapper<UserFollow>()
                                .select(UserFollow::getFollowedId)
                                .eq(UserFollow::getFollowerId, currentUserId));
                
                if (follows.isEmpty()) {
                    wrapper.eq(Post::getId, -1);
                } else {
                    List<Long> followedIds = follows.stream()
                            .map(UserFollow::getFollowedId)
                            .collect(Collectors.toList());
                    wrapper.in(Post::getAuthorId, followedIds);
                }
            }
        }

        // 作者筛选
        if (request.getAuthorId() != null) {
            wrapper.eq(Post::getAuthorId, request.getAuthorId());
        }

        // 展区筛选
        if (StringUtils.hasText(request.getSection())) {
            wrapper.eq(Post::getSection, request.getSection());
        }

        // 话题筛选（通过topic_post表关联）
        if (request.getTopicId() != null) {
            List<TopicPost> topicPosts = topicPostMapper.selectList(
                    new LambdaQueryWrapper<TopicPost>()
                            .eq(TopicPost::getTopicId, request.getTopicId()));
            
            if (topicPosts.isEmpty()) {
                // 如果话题下没有作品，返回空结果
                wrapper.eq(Post::getId, -1); // 不可能匹配的条件
            } else {
                List<Long> postIds = topicPosts.stream()
                        .map(TopicPost::getPostId)
                        .distinct()
                        .collect(Collectors.toList());
                wrapper.in(Post::getId, postIds);
            }
        }

        // 标签筛选（通过post_tag表关联）
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            
            // 获取所有匹配的标签ID
            List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                    .in(Tag::getName, request.getTags()));
            
            if (tags.isEmpty()) {
                wrapper.eq(Post::getId, -1);
            } else {
                List<Long> tagIds = tags.stream().map(Tag::getId).collect(Collectors.toList());
                List<Long> postIds = postTagMapper.selectList(
                        new LambdaQueryWrapper<PostTag>()
                                .in(PostTag::getTagId, tagIds))
                        .stream()
                        .map(PostTag::getPostId)
                        .distinct()
                        .collect(Collectors.toList());
                
                if (postIds.isEmpty()) {
                    wrapper.eq(Post::getId, -1);
                } else {
                    wrapper.in(Post::getId, postIds);
                }
            }
        }

        // 排序逻辑
        boolean isFollowing = Boolean.TRUE.equals(request.getOnlyFollowed());
        boolean isAllRecommendation = !StringUtils.hasText(request.getSection()) && !isFollowing;
        boolean excludePinned = Boolean.TRUE.equals(request.getExcludePinned());

        // 如果需要排除置顶作品
        if (excludePinned) {
            wrapper.eq(Post::getIsPinned, 0);
        }
        
        // 1. 关注列表：强制按时间倒序
        if (isFollowing) {
            wrapper.orderByDesc(Post::getCreatedAt);
        } 
        // 2. 全部推荐：不置顶，支持热门/最新
        else if (isAllRecommendation) {
            if ("hot".equals(request.getSortBy())) {
                // 热门排序：基于热度分和时间衰减 (Gravity Formula)
                // Score = (hot_score + 1) / (hours_since_publish + 2)^1.5
                wrapper.last("ORDER BY (hot_score / POW(TIMESTAMPDIFF(HOUR, created_at, NOW()) + 2, 1.5)) DESC");
            } else if ("newest".equals(request.getSortBy()) || "time".equals(request.getSortBy())) {
                wrapper.orderByDesc(Post::getCreatedAt);
            } else {
                // 默认按最新
                wrapper.orderByDesc(Post::getCreatedAt);
            }
        }
        // 3. 具体版块：支持热门/最新
        else {
            if ("hot".equals(request.getSortBy())) {
                 // 热门排序：同样使用时间衰减算法，防止霸榜
                 String sql = "ORDER BY ";
                 if (!excludePinned) {
                     sql += "is_pinned DESC, ";
                 }
                 sql += "(hot_score / POW(TIMESTAMPDIFF(HOUR, created_at, NOW()) + 2, 1.5)) DESC";
                 wrapper.last(sql);
            } else if ("like".equals(request.getSortBy())) {
                if (!excludePinned) wrapper.orderByDesc(Post::getIsPinned);
                wrapper.orderByDesc(Post::getLikeCount);
            } else if ("newest".equals(request.getSortBy()) || "time".equals(request.getSortBy())) {
                if (!excludePinned) wrapper.orderByDesc(Post::getIsPinned);
                wrapper.orderByDesc(Post::getCreatedAt);
            } else {
                // 版区默认按热度（带衰减）
                 String sql = "ORDER BY ";
                 if (!excludePinned) {
                     sql += "is_pinned DESC, ";
                 }
                 sql += "(hot_score / POW(TIMESTAMPDIFF(HOUR, created_at, NOW()) + 2, 1.5)) DESC";
                 wrapper.last(sql);
            }
        }

        IPage<Post> postPage = this.page(page, wrapper);

        // 转换为响应对象
        Page<PostResponse> responsePage = new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        List<PostResponse> responses = postPage.getRecords().stream()
                .map(post -> buildPostResponse(post, currentUserId))
                .collect(Collectors.toList());
        responsePage.setRecords(responses);

        return responsePage;
    }

    @Override
    public void incrementViewCount(Long postId) {
        Post post = this.getById(postId);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            this.updateById(post);
            calculateHotScore(postId);
        }
    }

    @Override
    public void incrementCommentCount(Long postId) {
        Post post = this.getById(postId);
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            this.updateById(post);
            calculateHotScore(postId);
        }
    }

    @Override
    public void decrementCommentCount(Long postId) {
        Post post = this.getById(postId);
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            this.updateById(post);
            calculateHotScore(postId);
        }
    }

    @Override
    public void calculateHotScore(Long postId) {
        Post post = this.getById(postId);
        if (post == null) return;

        // 热度算法：浏览量*1 + 点赞数*5 + 收藏数*3 + 评论数*2
        long hotScore = post.getViewCount() * 1
                + post.getLikeCount() * 5
                + post.getFavCount() * 3
                + post.getCommentCount() * 2;

        post.setHotScore(hotScore);
        this.updateById(post);
    }

    /**
     * 为已上传的图片添加水印（在发布作品时调用）
     */
    private void addWatermarkToImages(List<String> imageUrls, Long authorId) {
        try {
            // 获取用户信息作为水印文字
            String watermarkText = null;
            User user = userMapper.selectById(authorId);
            if (user != null) {
                watermarkText = (user.getNickname() != null && !user.getNickname().trim().isEmpty())
                        ? user.getNickname()
                        : user.getUsername();
            }

            // 处理作品图片列表
            if (imageUrls != null && !imageUrls.isEmpty()) {
                for (String imageUrl : imageUrls) {
                    if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                        addWatermarkToImage(imageUrl, watermarkText);
                    }
                }
            }
        } catch (Exception e) {
            // 水印添加失败不影响作品发布
            org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                    .warn("为图片添加水印时发生错误，但继续发布作品", e);
        }
    }

    /**
     * 为单个图片添加水印
     */
    private void addWatermarkToImage(String imageUrl, String watermarkText) {
        try {
            // 解析URL中的 /uploads/ 相对路径，保留子目录（如 post/ 或 avatar/）
            // 示例: http://localhost:8080/uploads/post/uuid.jpg -> 相对路径 post/uuid.jpg
            String relativePath = null;
            if (imageUrl != null) {
                int idx = imageUrl.indexOf("/uploads/");
                if (idx >= 0) {
                    relativePath = imageUrl.substring(idx + "/uploads/".length());
                } else {
                    // 兼容传入已是相对路径或仅文件名的情况
                    relativePath = imageUrl;
                    // 去掉可能的前导斜杠
                    if (relativePath.startsWith("/")) {
                        relativePath = relativePath.substring(1);
                    }
                }
            }
            if (relativePath == null || relativePath.isBlank()) {
                return;
            }
            
            // 构建文件路径
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path filePath = uploadDir.resolve(relativePath).normalize();
            
            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                        .warn("图片文件不存在，跳过水印处理: {}", filePath);
                return;
            }
            
            // 检查是否是图片文件
            String lowerFilename = relativePath.toLowerCase();
            if (!lowerFilename.endsWith(".jpg") && !lowerFilename.endsWith(".jpeg") 
                    && !lowerFilename.endsWith(".png") && !lowerFilename.endsWith(".gif")
                    && !lowerFilename.endsWith(".bmp")) {
                return;
            }
            
            // 添加水印
            boolean success = imageWatermarkUtil.addWatermark(filePath, watermarkText);
            if (success) {
                org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                        .info("成功为图片添加水印: {}, 水印文字: {}", relativePath, watermarkText);
            } else {
                org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                        .warn("为图片添加水印失败: {}", relativePath);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(PostServiceImpl.class)
                    .warn("处理图片水印时发生错误: {}", imageUrl, e);
        }
    }

    private void setPostTags(Post post, List<String> tags) {
        try {
            if (tags != null) {
                post.setTags(objectMapper.writeValueAsString(tags));
            }
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    private void linkTagsToPost(Long postId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) return;
        if (postId == null) return;

        for (String tagName : tagNames) {
            if (tagName == null || tagName.trim().isEmpty()) continue;
            
            Tag tag = tagService.getOrCreateTag(tagName.trim());
            if (tag != null && tag.getId() != null) {
                PostTag postTag = new PostTag();
                postTag.setPostId(postId);
                postTag.setTagId(tag.getId());
                postTagMapper.insert(postTag);
                tagService.incrementTagHotScore(tag.getId());
            }
        }
    }

    private PostResponse buildPostResponse(Post post, Long currentUserId) {
        User author = userMapper.selectById(post.getAuthorId());
        if (author == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        PostResponse.PostResponseBuilder builder = PostResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .authorName(author.getUsername())
                .authorNickname(author.getNickname())
                .authorAvatar(author.getAvatar())
                .title(post.getTitle())
                .content(post.getContent())
                .section(post.getSection())
                .watermarkFlag(post.getWatermarkFlag())
                .isPinned(post.getIsPinned())
                .isFeatured(post.getIsFeatured())
                .status(post.getStatus())
                .auditStatus(post.getAuditStatus())
                .auditReason(post.getAuditReason())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .favCount(post.getFavCount())
                .commentCount(post.getCommentCount())
                .hotScore(post.getHotScore())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt());

        // 解析JSON字段
        try {
            if (StringUtils.hasText(post.getImages())) {
                builder.images(objectMapper.readValue(post.getImages(), new TypeReference<List<String>>() {}));
            }
            if (StringUtils.hasText(post.getTags())) {
                builder.tags(objectMapper.readValue(post.getTags(), new TypeReference<List<String>>() {}));
            }
        } catch (Exception e) {
            // 忽略解析错误
        }

        // 检查当前用户是否已点赞/收藏
        if (currentUserId != null) {
            long likeCount = postLikeMapper.selectCount(
                    new LambdaQueryWrapper<PostLike>()
                            .eq(PostLike::getPostId, post.getId())
                            .eq(PostLike::getUserId, currentUserId));
            builder.isLiked(likeCount > 0);

            long favCount = favoriteItemMapper.selectCount(
                    new LambdaQueryWrapper<FavoriteItem>()
                            .eq(FavoriteItem::getPostId, post.getId())
                            .eq(FavoriteItem::getUserId, currentUserId));
            builder.isFavorited(favCount > 0);
        } else {
            builder.isLiked(false).isFavorited(false);
        }

        return builder.build();
    }

    @Override
    public PostResponse getUserDraft(Long userId) {
        // 查询用户最新的草稿（status=2）
        Post draft = this.getOne(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, userId)
                        .eq(Post::getStatus, 2)
                        .orderByDesc(Post::getUpdatedAt)
                        .last("LIMIT 1")
        );
        
        if (draft == null) {
            return null;
        }
        
        return buildPostResponse(draft, userId);
    }

    @Override
    @Transactional
    public Long saveOrUpdateDraft(Long authorId, PostCreateRequest request) {
        // 检查用户是否被禁言
        if (isUserMuted(authorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "您已被禁言，无法保存草稿");
        }
        
        // 查找用户是否已有草稿
        Post existingDraft = this.getOne(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, authorId)
                        .eq(Post::getStatus, 2)
                        .orderByDesc(Post::getUpdatedAt)
                        .last("LIMIT 1")
        );
        
        Post post;
        if (existingDraft != null) {
            // 更新现有草稿
            post = existingDraft;
        } else {
            // 创建新草稿
            post = new Post();
            post.setAuthorId(authorId);
            post.setViewCount(0L);
            post.setLikeCount(0L);
            post.setFavCount(0L);
            post.setCommentCount(0L);
            post.setHotScore(0L);
        }
        
        List<String> sensitiveWords = new ArrayList<>();
        if (request.getTitle() != null && StringUtils.hasText(request.getTitle())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getTitle()));
        }
        if (request.getContent() != null && StringUtils.hasText(request.getContent())) {
            // 过滤掉图片标签 [img:...] 和格式化标签后再进行敏感词检测
            String contentCleaned = request.getContent()
                    .replaceAll("\\[img:.*?\\]", "")
                    .replaceAll("\\[/?(b|i|quote)\\]", "");
            if (StringUtils.hasText(contentCleaned)) {
                sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(contentCleaned));
            }
        }
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            for (String tagName : request.getTags()) {
                if (org.springframework.util.StringUtils.hasText(tagName)) {
                    sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(tagName));
                }
            }
        }

        if (!sensitiveWords.isEmpty()) {
            List<String> uniqueWords = sensitiveWords.stream().distinct().collect(Collectors.toList());
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(), "保存草稿失败，包含违禁词：" + String.join(", ", uniqueWords));
        }
        
        if (request.getTitle() != null) {
            post.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getSection() != null) {
            post.setSection(request.getSection());
        }
        if (request.getWatermarkFlag() != null) {
            post.setWatermarkFlag(request.getWatermarkFlag() ? 1 : 0);
        }
        post.setStatus(2); // 草稿状态
        post.setAuditStatus(0); // 草稿不需要审核
        
        // 处理图片列表
        if (request.getImages() != null) {
            try {
                if (request.getImages().isEmpty()) {
                    post.setImages(null);
                } else {
                    post.setImages(objectMapper.writeValueAsString(request.getImages()));
                }
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
        }
        
        // 处理标签
        setPostTags(post, request.getTags());
        
        if (existingDraft != null) {
            // 更新现有草稿
            this.updateById(post);
            // 删除旧的标签关联
            postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, post.getId()));
        } else {
            // 创建新草稿
            this.save(post);
        }
        
        // 重新关联标签
        linkTagsToPost(post.getId(), request.getTags());
        
        return post.getId();
    }

    @Override
    public IPage<PostResponse> getUserFavorites(Long userId, Integer page, Integer pageSize) {
        // 先按收藏时间对收藏项分页
        Page<FavoriteItem> itemPage = new Page<>(page, pageSize);
        IPage<FavoriteItem> favoritePage = favoriteItemMapper.selectPage(
                itemPage,
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getUserId, userId)
                        .orderByDesc(FavoriteItem::getCreatedAt));
        
        if (favoritePage.getRecords().isEmpty()) {
            return new Page<>(page, pageSize);
        }
        
        // 本页收藏的postId顺序（按收藏时间降序）
        List<FavoriteItem> pageItems = favoritePage.getRecords();
        List<Long> postIds = pageItems.stream().map(FavoriteItem::getPostId).collect(Collectors.toList());
        
        // 查询这些作品（不改变顺序）
        List<Post> posts = this.list(new LambdaQueryWrapper<Post>()
                .in(Post::getId, postIds)
                .eq(Post::getStatus, 0)
                .eq(Post::getAuditStatus, 1));
        
        // 映射并按收藏时间顺序排序
        Map<Long, Post> postMap = posts.stream().collect(Collectors.toMap(Post::getId, p -> p));
        List<PostResponse> orderedResponses = pageItems.stream()
                .map(fi -> postMap.get(fi.getPostId()))
                .filter(Objects::nonNull)
                .map(p -> buildPostResponse(p, userId))
                .collect(Collectors.toList());
        
        Page<PostResponse> responsePage = new Page<>(favoritePage.getCurrent(), favoritePage.getSize(), favoritePage.getTotal());
        responsePage.setRecords(orderedResponses);
        return responsePage;
    }

    @Override
    public IPage<PostResponse> getFavoritesByFolder(Long folderId, Integer page, Integer pageSize, Long currentUserId) {
        // 先按收藏时间对收藏项分页（限定收藏夹）
        Page<FavoriteItem> itemPage = new Page<>(page, pageSize);
        IPage<FavoriteItem> favoritePage = favoriteItemMapper.selectPage(
                itemPage,
                new LambdaQueryWrapper<FavoriteItem>()
                        // 移除 userId 限制，改为只查 folderId
                        // 之前的逻辑：.eq(FavoriteItem::getUserId, userId)
                        .eq(FavoriteItem::getFolderId, folderId)
                        .orderByDesc(FavoriteItem::getCreatedAt));
        
        if (favoritePage.getRecords().isEmpty()) {
            return new Page<>(page, pageSize);
        }
        
        List<FavoriteItem> pageItems = favoritePage.getRecords();
        List<Long> postIds = pageItems.stream().map(FavoriteItem::getPostId).collect(Collectors.toList());
        
        List<Post> posts = this.list(new LambdaQueryWrapper<Post>()
                .in(Post::getId, postIds)
                .eq(Post::getStatus, 0)
                .eq(Post::getAuditStatus, 1));
        
        Map<Long, Post> postMap = posts.stream().collect(Collectors.toMap(Post::getId, p -> p));
        List<PostResponse> orderedResponses = pageItems.stream()
                .map(fi -> postMap.get(fi.getPostId()))
                .filter(Objects::nonNull)
                .map(p -> buildPostResponse(p, currentUserId))
                .collect(Collectors.toList());
        
        Page<PostResponse> responsePage = new Page<>(favoritePage.getCurrent(), favoritePage.getSize(), favoritePage.getTotal());
        responsePage.setRecords(orderedResponses);
        return responsePage;
    }

    @Override
    @Transactional
    public void pinPost(Long postId, Long moderatorId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        post.setIsPinned(1);
        this.updateById(post);
    }

    @Override
    @Transactional
    public void unpinPost(Long postId, Long moderatorId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        post.setIsPinned(0);
        this.updateById(post);
    }

    @Override
    @Transactional
    public void featurePost(Long postId, Long moderatorId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        post.setIsFeatured(1);
        this.updateById(post);
    }

    @Override
    @Transactional
    public void unfeaturePost(Long postId, Long moderatorId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        post.setIsFeatured(0);
        this.updateById(post);
    }

    @Override
    public IPage<PostResponse> getPinnedPosts(String section, Integer page, Integer pageSize) {
        Page<Post> pageRequest = new Page<>(page, pageSize);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getIsPinned, 1)
                .eq(Post::getStatus, 0)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        
        if (section != null && !section.isEmpty()) {
            wrapper.eq(Post::getSection, section);
        }
        
        IPage<Post> pageResult = this.page(pageRequest, wrapper);
        Page<PostResponse> responsePage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        List<PostResponse> responses = pageResult.getRecords().stream()
                .map(post -> buildPostResponse(post, null))
                .collect(Collectors.toList());
        responsePage.setRecords(responses);
        return responsePage;
    }

    @Override
    public IPage<PostResponse> getFeaturedPosts(String section, Integer page, Integer pageSize) {
        Page<Post> pageRequest = new Page<>(page, pageSize);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getIsFeatured, 1)
                .eq(Post::getStatus, 0)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        
        if (section != null && !section.isEmpty()) {
            wrapper.eq(Post::getSection, section);
        }
        
        IPage<Post> pageResult = this.page(pageRequest, wrapper);
        Page<PostResponse> responsePage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        List<PostResponse> responses = pageResult.getRecords().stream()
                .map(post -> buildPostResponse(post, null))
                .collect(Collectors.toList());
        responsePage.setRecords(responses);
        return responsePage;
    }

    @Override
    public IPage<PostResponse> getAppealablePosts(Long userId, Integer page, Integer pageSize, List<Long> excludePostIds) {
        Page<Post> pageRequest = new Page<>(page, pageSize);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getAuthorId, userId)
                .and(w -> w.eq(Post::getAuditStatus, 2) // 被驳回
                        .or().eq(Post::getAuditStatus, 0) // 审核中 (被举报后立即变为 0)
                        .or().eq(Post::getStatus, 1)); // 已下架
        
        // 排除已成功的申诉作品
        if (excludePostIds != null && !excludePostIds.isEmpty()) {
            wrapper.notIn(Post::getId, excludePostIds);
        }

        wrapper.orderByDesc(Post::getUpdatedAt);
        
        IPage<Post> pageResult = this.page(pageRequest, wrapper);
        Page<PostResponse> responsePage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        List<PostResponse> responses = pageResult.getRecords().stream()
                .map(post -> buildPostResponse(post, userId))
                .collect(Collectors.toList());
        responsePage.setRecords(responses);
        return responsePage;
    }
}
