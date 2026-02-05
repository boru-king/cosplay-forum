package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.CommentCreateRequest;
import com.cosforum.dto.CommentResponse;
import com.cosforum.entity.Comment;
import com.cosforum.entity.Post;
import com.cosforum.entity.Punish;
import com.cosforum.entity.User;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.PunishMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.CommentService;
import com.cosforum.service.NotifyService;
import com.cosforum.service.PostService;
import com.cosforum.util.MentionParser;
import com.cosforum.util.SensitiveWordFilter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final PostService postService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final MentionParser mentionParser;
    private final NotifyService notifyService;
    private final ObjectMapper objectMapper;
    private final PunishMapper punishMapper;
    private final com.cosforum.mapper.CommentLikeMapper commentLikeMapper;

    public CommentServiceImpl(PostMapper postMapper, UserMapper userMapper, PostService postService, 
                              SensitiveWordFilter sensitiveWordFilter, MentionParser mentionParser,
                              NotifyService notifyService, ObjectMapper objectMapper, PunishMapper punishMapper,
                              com.cosforum.mapper.CommentLikeMapper commentLikeMapper) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.postService = postService;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.mentionParser = mentionParser;
        this.notifyService = notifyService;
        this.objectMapper = objectMapper;
        this.punishMapper = punishMapper;
        this.commentLikeMapper = commentLikeMapper;
    }

    @Override
    @Transactional
    public Long createComment(Long userId, CommentCreateRequest request) {
        // 检查用户是否被禁言
        if (isUserMuted(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "您已被禁言，无法发表评论");
        }
        
        // 验证作品是否存在
        Post post = postMapper.selectById(request.getPostId());
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        Comment comment = new Comment();
        comment.setPostId(request.getPostId());
        comment.setUserId(userId);
        
        // 处理父评论ID（数据库设计parent_id默认为0表示顶级评论）
        Long parentId = request.getParentId() != null && request.getParentId() > 0 ? request.getParentId() : 0L;
        comment.setParentId(parentId);
        
        // 如果是回复，验证父评论是否存在并设置rootId
        Long rootId = 0L;
        if (parentId > 0) {
            Comment parentComment = this.getById(parentId);
            if (parentComment == null || !parentComment.getPostId().equals(request.getPostId())) {
                throw new BusinessException(ErrorCode.NOT_FOUND);
            }
            // rootId：如果是顶级评论则为自己的id（保存后设置），如果是回复则使用父评论的rootId
            rootId = parentComment.getRootId() > 0 ? parentComment.getRootId() : parentId;
        }
        comment.setRootId(rootId);
        
        // 计算楼层号（只统计顶级评论的楼层）
        if (parentId == 0) {
            Long maxFloor = this.getMaxFloor(request.getPostId());
            comment.setFloor((int)(maxFloor + 1));
        } else {
            comment.setFloor(0); // 回复不设置楼层号
        }
        
        // 敏感词检测
        List<String> sensitiveWords = sensitiveWordFilter.findSensitiveWords(request.getContent());
        if (!sensitiveWords.isEmpty()) {
            List<String> uniqueWords = sensitiveWords.stream().distinct().collect(Collectors.toList());
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(), "评论失败，包含违禁词：" + String.join(", ", uniqueWords));
        }
        
        // 解析@用户提醒
        String atUsersJson = mentionParser.parseAndGetUserIdsJson(request.getContent());
        
        comment.setContent(request.getContent());
        comment.setAtUsers(atUsersJson);
        comment.setStatus(0);
        comment.setLikeCount(0);

        this.save(comment);
        
        // 如果是顶级评论，更新rootId为自己的id
        if (parentId == 0) {
            comment.setRootId(comment.getId());
            this.updateById(comment);
        }

        // 更新作品的评论数（包括顶级评论和回复）
        postService.incrementCommentCount(request.getPostId());

        // 发送通知
        sendCommentNotifications(comment, post, userId);

        return comment.getId();
    }

    /**
     * 发送评论相关通知
     */
    private void sendCommentNotifications(Comment comment, Post post, Long commenterId) {
        User commenter = userMapper.selectById(commenterId);
        if (commenter == null) return;

        String commenterName = commenter.getNickname() != null ? commenter.getNickname() : commenter.getUsername();
        Set<Long> notifiedUserIds = new HashSet<>(); // 避免重复通知

        // 1. 如果是顶级评论，通知作品作者（如果评论者不是作者本人）
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            Long postAuthorId = post.getAuthorId();
            if (!postAuthorId.equals(commenterId)) {
                String content = String.format("%s 评论了您的作品《%s》", commenterName, post.getTitle());
                notifyService.sendNotify(postAuthorId, "comment", comment.getPostId(), content);
                notifiedUserIds.add(postAuthorId);
            }
        } else {
            // 2. 如果是回复评论，通知被回复的用户（如果回复者不是被回复者本人）
            Comment parentComment = this.getById(comment.getParentId());
            if (parentComment != null) {
                Long parentCommenterId = parentComment.getUserId();
                if (!parentCommenterId.equals(commenterId)) {
                    String content = String.format("%s 回复了您的评论", commenterName);
                    notifyService.sendNotify(parentCommenterId, "reply", comment.getId(), content);
                    notifiedUserIds.add(parentCommenterId);
                }
            }
        }

        // 3. 通知被@的用户（排除已通知的用户、评论者本人、作品作者）
        if (comment.getAtUsers() != null && !comment.getAtUsers().isEmpty()) {
            try {
                List<Long> atUserIds = objectMapper.readValue(comment.getAtUsers(), new TypeReference<List<Long>>() {});
                for (Long atUserId : atUserIds) {
                    // 排除评论者本人、作品作者、已通知的用户
                    if (!atUserId.equals(commenterId) 
                        && !atUserId.equals(post.getAuthorId())
                        && !notifiedUserIds.contains(atUserId)) {
                        String content = String.format("%s 在评论中@了您", commenterName);
                        notifyService.sendNotify(atUserId, "mention", comment.getId(), content);
                        notifiedUserIds.add(atUserId);
                    }
                }
            } catch (Exception e) {
                // 忽略JSON解析错误
            }
        }
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = this.getById(commentId);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 只有评论作者或作品作者可以删除评论
        Post post = postMapper.selectById(comment.getPostId());
        if (!comment.getUserId().equals(userId) && (post == null || !post.getAuthorId().equals(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 收集所有需要删除的评论ID（包括自身和所有子回复）
        Set<Long> commentsToDelete = new HashSet<>();
        commentsToDelete.add(commentId);
        collectDescendants(commentId, commentsToDelete);

        // 统计并删除
        long countToRemove = 0;
        long likesToRemove = 0;
        List<Comment> allComments = this.listByIds(commentsToDelete);

        for (Comment c : allComments) {
             // 只有当前未删除的才计算在内
             if (c.getStatus() == 0) {
                 countToRemove++;
                 if (c.getLikeCount() != null) {
                     likesToRemove += c.getLikeCount();
                 }
                 // 标记删除
                 c.setStatus(2);
                 this.updateById(c);
             }
        }
        
        // 更新作品统计数据
        if (post != null && countToRemove > 0) {
            post.setLikeCount(Math.max(0, post.getLikeCount() - likesToRemove));
            post.setCommentCount(Math.max(0, post.getCommentCount() - countToRemove));
            postMapper.updateById(post);
            // 重新计算热度分
            postService.calculateHotScore(post.getId());
        }
    }

    /**
     * 递归收集所有子回复ID
     */
    private void collectDescendants(Long parentId, Set<Long> results) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, parentId)
                .ne(Comment::getStatus, 2); // 只查找未删除的
        List<Comment> children = this.list(wrapper);
        
        for (Comment child : children) {
            results.add(child.getId());
            collectDescendants(child.getId(), results);
        }
    }

    @Override
    public IPage<CommentResponse> getCommentsByPostId(Long postId, Integer page, Integer pageSize, Long currentUserId) {
        Page<Comment> pageParam = new Page<>(page, pageSize);

        // 查询顶级评论（parent_id = 0）
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getParentId, 0)
                .eq(Comment::getStatus, 0)
                .orderByAsc(Comment::getFloor); // 按楼层号排序

        IPage<Comment> commentPage = this.page(pageParam, wrapper);

        // 转换为响应对象
        Page<CommentResponse> responsePage = new Page<>(commentPage.getCurrent(), commentPage.getSize(), commentPage.getTotal());
        List<CommentResponse> comments = commentPage.getRecords().stream()
                .map(comment -> buildCommentResponse(comment, currentUserId))
                .collect(Collectors.toList());

        // 加载每条顶级评论的回复（递归加载所有层级的回复）
        for (CommentResponse comment : comments) {
            List<CommentResponse> replies = getRepliesRecursive(comment.getId(), currentUserId);
            comment.setReplies(replies);
        }

        responsePage.setRecords(comments);
        return responsePage;
    }

    /**
     * 获取评论的回复列表（递归加载所有层级的回复）
     */
    private List<CommentResponse> getRepliesRecursive(Long parentId, Long currentUserId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, parentId)
                .eq(Comment::getStatus, 0)
                .orderByAsc(Comment::getCreatedAt);

        List<Comment> replies = this.list(wrapper);
        List<CommentResponse> replyResponses = replies.stream()
                .map(comment -> buildCommentResponse(comment, currentUserId))
                .collect(Collectors.toList());
        
        // 递归加载每条回复的子回复
        for (CommentResponse reply : replyResponses) {
            List<CommentResponse> nestedReplies = getRepliesRecursive(reply.getId(), currentUserId);
            reply.setReplies(nestedReplies);
        }
        
        return replyResponses;
    }

    /**
     * 构建评论响应对象
     */
    private CommentResponse buildCommentResponse(Comment comment, Long currentUserId) {
        User user = userMapper.selectById(comment.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 如果是顶级评论，parentId应该为0，但在响应中可以返回null（可选）
        Long parentId = comment.getParentId() != null && comment.getParentId() > 0 ? comment.getParentId() : null;
        
        // 如果是回复，获取父评论的用户信息
        String parentUsername = null;
        String parentNickname = null;
        if (parentId != null && parentId > 0) {
            Comment parentComment = this.getById(parentId);
            if (parentComment != null) {
                User parentUser = userMapper.selectById(parentComment.getUserId());
                if (parentUser != null) {
                    parentUsername = parentUser.getUsername();
                    parentNickname = parentUser.getNickname();
                }
            }
        }
        
        // 检查当前用户是否已点赞
        Boolean isLiked = false;
        if (currentUserId != null) {
            long likeCount = commentLikeMapper.selectCount(
                    new LambdaQueryWrapper<com.cosforum.entity.CommentLike>()
                            .eq(com.cosforum.entity.CommentLike::getCommentId, comment.getId())
                            .eq(com.cosforum.entity.CommentLike::getUserId, currentUserId));
            isLiked = likeCount > 0;
        }
        
        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .parentId(parentId)
                .rootId(comment.getRootId())
                .parentUsername(parentUsername)
                .parentNickname(parentNickname)
                .content(comment.getContent())
                .status(comment.getStatus())
                .likeCount(comment.getLikeCount() != null ? comment.getLikeCount() : 0)
                .isLiked(isLiked)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    @Override
    public Long getCommentCountByPostId(Long postId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getParentId, 0)
                .eq(Comment::getStatus, 0);
        return this.count(wrapper);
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
     * 获取作品的最大楼层号
     */
    private Long getMaxFloor(Long postId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getParentId, 0)
                .eq(Comment::getStatus, 0)
                .orderByDesc(Comment::getFloor)
                .last("LIMIT 1");
        Comment lastComment = this.getOne(wrapper);
        return lastComment != null ? lastComment.getFloor().longValue() : 0L;
    }
}
