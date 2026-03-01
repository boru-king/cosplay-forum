package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.AppealRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.dto.PostResponse;
import com.cosforum.dto.PunishResponse;
import com.cosforum.entity.Appeal;
import com.cosforum.entity.Punish;
import com.cosforum.entity.User;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.PunishMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AppealService;
import com.cosforum.service.PostService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppealServiceImpl implements AppealService {

    private final AppealMapper appealMapper;
    private final UserMapper userMapper;
    private final PostService postService;
    private final PunishMapper punishMapper;
    private final com.cosforum.mapper.CommentMapper commentMapper;

    public AppealServiceImpl(AppealMapper appealMapper, UserMapper userMapper, 
                             PostService postService, PunishMapper punishMapper,
                             com.cosforum.mapper.CommentMapper commentMapper) {
        this.appealMapper = appealMapper;
        this.userMapper = userMapper;
        this.postService = postService;
        this.punishMapper = punishMapper;
        this.commentMapper = commentMapper;
    }

    @Override
    @Transactional
    public Long createAppeal(Long userId, AppealRequest request) {
        Appeal appeal = new Appeal();
        appeal.setUserId(userId);
        appeal.setTargetId(request.getTargetId());
        appeal.setType(request.getType());
        appeal.setContent(request.getContent());
        appeal.setStatus(0); // 待处理
        
        // 设置punishId（如果提供了）
        if (request.getPunishId() != null) {
            appeal.setPunishId(request.getPunishId());
        } else if ("punish".equals(request.getType())) {
            // 如果是处罚申诉且目标类型是处罚，使用targetId作为punishId
            appeal.setPunishId(request.getTargetId());
        }
        
        appealMapper.insert(appeal);
        return appeal.getId();
    }

    @Override
    public IPage<AppealResponse> getMyAppeals(Long userId, Integer page, Integer pageSize) {
        Page<Appeal> appealPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Appeal> wrapper = new LambdaQueryWrapper<Appeal>()
                .eq(Appeal::getUserId, userId)
                .orderByDesc(Appeal::getCreatedAt);
        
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
                    .targetId(appeal.getTargetId())
                    .type(appeal.getType())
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
    public AppealResponse getAppealDetail(Long appealId, Long userId) {
        Appeal appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        
        // 只能查看自己的申诉
        if (!appeal.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        User user = userMapper.selectById(appeal.getUserId());
        User handler = appeal.getHandlerId() != null ? userMapper.selectById(appeal.getHandlerId()) : null;
        
        return AppealResponse.builder()
                .id(appeal.getId())
                .userId(appeal.getUserId())
                .username(user != null ? user.getUsername() : null)
                .nickname(user != null ? user.getNickname() : null)
                .punishId(appeal.getPunishId())
                .targetId(appeal.getTargetId())
                .type(appeal.getType())
                .content(appeal.getContent())
                .status(appeal.getStatus())
                .handleReason(appeal.getHandleReason())
                .handlerId(appeal.getHandlerId())
                .handlerName(handler != null ? handler.getNickname() : null)
                .handledAt(appeal.getHandledAt())
                .createdAt(appeal.getCreatedAt())
                .updatedAt(appeal.getUpdatedAt())
                .build();
    }

    @Override
    public IPage<PostResponse> getAppealablePosts(Long userId, Integer page, Integer pageSize) {
        // 1. 查找该用户正在“申诉中”的作品ID (status=0表示待处理)
        // 注意：不再排除“已通过”的作品，因为如果作品再次被举报下架，用户应该能再次申诉
        List<Long> pendingPostIds = appealMapper.selectList(
                new LambdaQueryWrapper<Appeal>()
                        .eq(Appeal::getUserId, userId)
                        .eq(Appeal::getType, "post")
                        .eq(Appeal::getStatus, 0) // 0: 待处理
                        .isNotNull(Appeal::getTargetId))
                .stream()
                .map(Appeal::getTargetId)
                .collect(Collectors.toList());

        return postService.getAppealablePosts(userId, page, pageSize, pendingPostIds);
    }

    @Override
    public IPage<com.cosforum.dto.CommentResponse> getAppealableComments(Long userId, Integer page, Integer pageSize) {
        // 1. 查找正在“申诉中”的评论ID
        List<Long> pendingCommentIds = appealMapper.selectList(
                new LambdaQueryWrapper<Appeal>()
                        .eq(Appeal::getUserId, userId)
                        .eq(Appeal::getType, "comment")
                        .eq(Appeal::getStatus, 0)
                        .isNotNull(Appeal::getTargetId))
                .stream()
                .map(Appeal::getTargetId)
                .collect(Collectors.toList());

        Page<com.cosforum.entity.Comment> commentPage = new Page<>(page, pageSize);
        // 查询状态为2（删除）或1（隐藏）的评论
        LambdaQueryWrapper<com.cosforum.entity.Comment> wrapper = new LambdaQueryWrapper<com.cosforum.entity.Comment>()
                .eq(com.cosforum.entity.Comment::getUserId, userId)
                .and(w -> w.eq(com.cosforum.entity.Comment::getStatus, 2)
                        .or().eq(com.cosforum.entity.Comment::getStatus, 1));
        
        // 2. 排除“申诉中”的，防止重复提交
        if (!pendingCommentIds.isEmpty()) {
            wrapper.notIn(com.cosforum.entity.Comment::getId, pendingCommentIds);
        }

        wrapper.orderByDesc(com.cosforum.entity.Comment::getCreatedAt);
        
        IPage<com.cosforum.entity.Comment> commentIPage = commentMapper.selectPage(commentPage, wrapper);
        
        return commentIPage.convert(comment -> {
            User user = userMapper.selectById(comment.getUserId());
            return com.cosforum.dto.CommentResponse.builder()
                    .id(comment.getId())
                    .postId(comment.getPostId())
                    .userId(comment.getUserId())
                    .username(user != null ? user.getUsername() : null)
                    .nickname(user != null ? user.getNickname() : null)
                    .content(comment.getContent())
                    .status(comment.getStatus())
                    .createdAt(comment.getCreatedAt())
                    .build();
        });
    }

    @Override
    public IPage<PunishResponse> getMyPunishes(Long userId, Integer page, Integer pageSize) {
        // 1. 查找正在“申诉中”的处罚记录ID
        List<Long> pendingPunishIds = appealMapper.selectList(
                new LambdaQueryWrapper<Appeal>()
                        .eq(Appeal::getUserId, userId)
                        .eq(Appeal::getStatus, 0)
                        .isNotNull(Appeal::getPunishId))
                .stream()
                .map(Appeal::getPunishId)
                .collect(Collectors.toList());

        Page<Punish> punishPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Punish> wrapper = new LambdaQueryWrapper<Punish>()
                .eq(Punish::getUserId, userId);
        
        // 2. 排除“申诉中”的记录
        if (!pendingPunishIds.isEmpty()) {
            wrapper.notIn(Punish::getId, pendingPunishIds);
        }
        
        // 3. 仅显示当前“有效”的处罚：
        // 规则：endAt 为空（永久）或者 endAt 大于当前时间（未过期/未被手动解除）
        // 已经解除的处罚会自动过滤掉，不需要再排除“已通过”的ID
        wrapper.and(w -> w.isNull(Punish::getEndAt)
                .or().gt(Punish::getEndAt, LocalDateTime.now()));
        
        wrapper.orderByDesc(Punish::getCreatedAt);
        
        IPage<Punish> punishIPage = punishMapper.selectPage(punishPage, wrapper);
        
        return punishIPage.convert(punish -> {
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
        });
    }
}
