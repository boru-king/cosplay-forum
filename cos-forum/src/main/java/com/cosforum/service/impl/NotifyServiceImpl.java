package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosforum.dto.NotifyResponse;
import com.cosforum.entity.Appeal;
import com.cosforum.entity.Notify;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.mapper.NotifyMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.service.NotifyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotifyServiceImpl implements NotifyService {

    private final NotifyMapper notifyMapper;
    private final AppealMapper appealMapper;
    private final PostMapper postMapper;

    public NotifyServiceImpl(NotifyMapper notifyMapper, AppealMapper appealMapper, PostMapper postMapper) {
        this.notifyMapper = notifyMapper;
        this.appealMapper = appealMapper;
        this.postMapper = postMapper;
    }

    @Override
    @Transactional
    public void sendNotify(Long userId, String type, Long refId, String content) {
        Notify notify = new Notify();
        notify.setUserId(userId);
        notify.setType(type);
        notify.setRefId(refId);
        notify.setContent(content);
        notify.setIsRead(0); // 未读
        notifyMapper.insert(notify);
    }

    @Override
    public IPage<NotifyResponse> getMyNotifies(Long userId, Integer page, Integer pageSize, Boolean unreadOnly) {
        Page<Notify> notifyPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Notify> wrapper = new LambdaQueryWrapper<Notify>()
                .eq(Notify::getUserId, userId);
        
        // 如果只查询未读消息
        if (unreadOnly != null && unreadOnly) {
            wrapper.eq(Notify::getIsRead, 0);
        }
        
        wrapper.orderByDesc(Notify::getCreatedAt);
        
        IPage<Notify> notifyIPage = notifyMapper.selectPage(notifyPage, wrapper);
        
        return notifyIPage.convert(notify -> {
            String typeName = getNotifyTypeName(notify.getType());
            Integer appealStatus = null;
            
            // 检查是否有相关申诉
            if (notify.getRefId() != null) {
                String targetType = null;
                Long targetId = notify.getRefId();
                
                if ("post_audit_reject".equals(notify.getType()) 
                        || "post_take_down".equals(notify.getType()) 
                        || "post_delete".equals(notify.getType())) {
                    targetType = "post";
                } else if ("user_warn".equals(notify.getType()) 
                        || "user_mute".equals(notify.getType())) {
                    targetType = "punish";
                } else if ("user_ban".equals(notify.getType())) {
                    // user_ban 的 refId 现在也是 punishId
                    targetType = "punish";
                }
                
                if (targetType != null) {
                    Appeal appeal = appealMapper.selectOne(new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getUserId, userId)
                            .eq(Appeal::getType, targetType)
                            .eq(Appeal::getTargetId, targetId)
                            // 申诉时间必须晚于通知时间（确保是针对该次处罚/通知的申诉）
                            .ge(Appeal::getCreatedAt, notify.getCreatedAt())
                            .orderByDesc(Appeal::getCreatedAt)
                            .last("LIMIT 1"));
                    
                    if (appeal != null) {
                        appealStatus = appeal.getStatus();
                    }
                }
                
                // 如果是作品下架通知，但作品已经恢复正常（status=0）或审核通过（auditStatus=1），则不显示申诉按钮
                if ("post_take_down".equals(notify.getType()) && "post".equals(targetType)) {
                    com.cosforum.entity.Post post = postMapper.selectById(targetId);
                    if (post != null && (post.getStatus() == 0 || post.getAuditStatus() == 1)) {
                        // 作品已恢复，不需要申诉，设置为特殊值（例如-1）表示不显示申诉
                        appealStatus = -1;
                    }
                }
            }

            return NotifyResponse.builder()
                    .id(notify.getId())
                    .userId(notify.getUserId())
                    .type(notify.getType())
                    .typeName(typeName)
                    .refId(notify.getRefId())
                    .content(notify.getContent())
                    .isRead(notify.getIsRead())
                    .appealStatus(appealStatus)
                    .createdAt(notify.getCreatedAt())
                    .build();
        });
    }

    @Override
    @Transactional
    public void markAsRead(Long notifyId, Long userId) {
        LambdaUpdateWrapper<Notify> wrapper = new LambdaUpdateWrapper<Notify>()
                .eq(Notify::getId, notifyId)
                .eq(Notify::getUserId, userId)
                .set(Notify::getIsRead, 1);
        notifyMapper.update(null, wrapper);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Notify> wrapper = new LambdaUpdateWrapper<Notify>()
                .eq(Notify::getUserId, userId)
                .eq(Notify::getIsRead, 0)
                .set(Notify::getIsRead, 1);
        notifyMapper.update(null, wrapper);
    }

    @Override
    @Transactional
    public void clearAll(Long userId) {
        notifyMapper.delete(
                new LambdaQueryWrapper<Notify>()
                        .eq(Notify::getUserId, userId));
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return notifyMapper.selectCount(
                new LambdaQueryWrapper<Notify>()
                        .eq(Notify::getUserId, userId)
                        .eq(Notify::getIsRead, 0));
    }

    private String getNotifyTypeName(String type) {
        switch (type) {
            case "post_audit_pass":
                return "作品审核通过";
            case "post_audit_reject":
                return "作品审核驳回";
            case "post_take_down":
                return "作品下架";
            case "post_restore":
                return "作品恢复";
            case "post_delete":
                return "作品删除";
            case "user_warn":
                return "用户警告";
            case "user_mute":
                return "用户禁言";
            case "user_unmute":
                return "解除禁言";
            case "user_ban":
                return "账号封禁";
            case "user_unban":
                return "账号解封";
            case "appeal_approve":
                return "申诉通过";
            case "appeal_reject":
                return "申诉驳回";
            case "comment":
                return "评论";
            case "reply":
                return "回复";
            case "mention":
                return "@提醒";
            case "like":
                return "点赞";
            case "favorite":
                return "收藏";
            case "follow":
                return "关注";
            default:
                return "系统通知";
        }
    }
}
