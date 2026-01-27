package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.AppealRequest;
import com.cosforum.dto.AppealResponse;
import com.cosforum.entity.Appeal;
import com.cosforum.entity.User;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.AppealService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppealServiceImpl implements AppealService {

    private final AppealMapper appealMapper;
    private final UserMapper userMapper;

    public AppealServiceImpl(AppealMapper appealMapper, UserMapper userMapper) {
        this.appealMapper = appealMapper;
        this.userMapper = userMapper;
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
}
