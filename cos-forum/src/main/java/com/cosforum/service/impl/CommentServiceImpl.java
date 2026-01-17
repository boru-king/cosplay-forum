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
import com.cosforum.entity.User;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.CommentService;
import com.cosforum.service.PostService;
import com.cosforum.util.MentionParser;
import com.cosforum.util.SensitiveWordFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final PostService postService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final MentionParser mentionParser;

    public CommentServiceImpl(PostMapper postMapper, UserMapper userMapper, PostService postService, 
                              SensitiveWordFilter sensitiveWordFilter, MentionParser mentionParser) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.postService = postService;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.mentionParser = mentionParser;
    }

    @Override
    @Transactional
    public Long createComment(Long userId, CommentCreateRequest request) {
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
        
        // 敏感词过滤
        String filteredContent = sensitiveWordFilter.filterSensitiveWords(request.getContent());
        if (sensitiveWordFilter.containsSensitiveWord(request.getContent())) {
            // 记录敏感词命中
            sensitiveWordFilter.findSensitiveWords(request.getContent())
                    .forEach(sensitiveWordFilter::recordHit);
        }
        
        // 解析@用户提醒
        String atUsersJson = mentionParser.parseAndGetUserIdsJson(filteredContent);
        
        comment.setContent(filteredContent);
        comment.setAtUsers(atUsersJson);
        comment.setStatus(0);
        comment.setLikeCount(0);

        this.save(comment);
        
        // 如果是顶级评论，更新rootId为自己的id
        if (parentId == 0) {
            comment.setRootId(comment.getId());
            this.updateById(comment);
            // 更新作品的评论数（只统计顶级评论）
            postService.incrementCommentCount(request.getPostId());
        }

        return comment.getId();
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

        comment.setStatus(2); // 2表示已删除（数据库设计：0正常 1隐藏 2删除）
        this.updateById(comment);

        // 更新作品的评论数（只统计顶级评论）
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            postService.decrementCommentCount(comment.getPostId());
        }
    }

    @Override
    public IPage<CommentResponse> getCommentsByPostId(Long postId, Integer page, Integer pageSize) {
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
                .map(this::buildCommentResponse)
                .collect(Collectors.toList());

        // 加载每条顶级评论的回复（二级评论）
        for (CommentResponse comment : comments) {
            List<CommentResponse> replies = getReplies(comment.getId());
            comment.setReplies(replies);
        }

        responsePage.setRecords(comments);
        return responsePage;
    }

    /**
     * 获取评论的回复列表
     */
    private List<CommentResponse> getReplies(Long parentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, parentId)
                .eq(Comment::getStatus, 0)
                .orderByAsc(Comment::getCreatedAt);

        List<Comment> replies = this.list(wrapper);
        return replies.stream()
                .map(this::buildCommentResponse)
                .collect(Collectors.toList());
    }

    /**
     * 构建评论响应对象
     */
    private CommentResponse buildCommentResponse(Comment comment) {
        User user = userMapper.selectById(comment.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 如果是顶级评论，parentId应该为0，但在响应中可以返回null（可选）
        Long parentId = comment.getParentId() != null && comment.getParentId() > 0 ? comment.getParentId() : null;
        
        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .parentId(parentId)
                .content(comment.getContent())
                .status(comment.getStatus())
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
