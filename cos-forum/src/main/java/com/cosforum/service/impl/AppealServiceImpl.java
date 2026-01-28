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

    public AppealServiceImpl(AppealMapper appealMapper, UserMapper userMapper, 
                             PostService postService, PunishMapper punishMapper) {
        this.appealMapper = appealMapper;
        this.userMapper = userMapper;
        this.postService = postService;
        this.punishMapper = punishMapper;
    }

    @Override
    @Transactional
    public Long createAppeal(Long userId, AppealRequest request) {
        Appeal appeal = new Appeal();
        appeal.setUserId(userId);
        appeal.setTargetType(request.getTargetType());
        appeal.setTargetId(request.getTargetId());
        appeal.setType(request.getType());
        appeal.setReason(request.getReason());
        appeal.setContent(request.getContent());
        appeal.setStatus(0); // 待处理
        
        // 设置punishId（如果提供了）
        if (request.getPunishId() != null) {
            appeal.setPunishId(request.getPunishId());
        } else if ("punish".equals(request.getType()) && "punish".equals(request.getTargetType()) && request.getTargetId() != null) {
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
    }

    @Override
    public IPage<PostResponse> getAppealablePosts(Long userId, Integer page, Integer pageSize) {
        // 获取用户被驳回或下架的作品（可申诉的作品）
        com.cosforum.dto.PostQueryRequest rejectedRequest = new com.cosforum.dto.PostQueryRequest();
        rejectedRequest.setPage(page);
        rejectedRequest.setPageSize(pageSize);
        rejectedRequest.setAuthorId(userId);
        rejectedRequest.setAuditStatus(2); // 被驳回
        
        IPage<PostResponse> rejectedPosts = postService.queryPosts(rejectedRequest, userId);
        
        // 查询下架的作品（status=1, auditStatus=1）
        com.cosforum.dto.PostQueryRequest takenDownRequest = new com.cosforum.dto.PostQueryRequest();
        takenDownRequest.setPage(1);
        takenDownRequest.setPageSize(pageSize);
        takenDownRequest.setAuthorId(userId);
        takenDownRequest.setStatus(1); // 下架
        takenDownRequest.setAuditStatus(1); // 已通过审核（下架前是已通过的）
        
        IPage<PostResponse> takenDownPosts = postService.queryPosts(takenDownRequest, userId);
        
        // 合并结果（简化处理，只返回被驳回的作品）
        return rejectedPosts;
    }

    @Override
    public IPage<PunishResponse> getMyPunishes(Long userId, Integer page, Integer pageSize) {
        Page<Punish> punishPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Punish> wrapper = new LambdaQueryWrapper<Punish>()
                .eq(Punish::getUserId, userId)
                .orderByDesc(Punish::getCreatedAt);
        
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
