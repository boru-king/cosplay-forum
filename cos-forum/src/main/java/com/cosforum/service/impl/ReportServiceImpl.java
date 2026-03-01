package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.common.ErrorCode;
import com.cosforum.dto.ReportCreateRequest;
import com.cosforum.entity.Post;
import com.cosforum.entity.Report;
import com.cosforum.entity.User;
import com.cosforum.mapper.CommentMapper;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.ReportMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.service.ReportService;
import com.cosforum.service.NotifyService;
import com.cosforum.mapper.AppealMapper;
import com.cosforum.entity.Appeal;
import com.cosforum.vo.ReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final NotifyService notifyService;
    private final AppealMapper appealMapper;
    private final com.cosforum.service.AdminService adminService;

    @Override
    @Transactional
    public void createReport(Long userId, ReportCreateRequest request) {
        // Check if target exists
        if ("POST".equalsIgnoreCase(request.getTargetType())) {
            Post post = postMapper.selectById(request.getTargetId());
            if (post == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND);
            }
            // Hide the post immediately
            post.setAuditStatus(0); // Set to Pending/Hidden
            postMapper.updateById(post);
            
            // 发送系统通知给作者
            notifyService.sendNotify(post.getAuthorId(), "content_reported", post.getId(),
                "您的作品《" + post.getTitle() + "》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。");
        } else if ("COMMENT".equalsIgnoreCase(request.getTargetType())) {
            com.cosforum.entity.Comment comment = commentMapper.selectById(request.getTargetId());
            if (comment == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND);
            }
            // Hide the comment immediately
            comment.setStatus(1); // Set to Hidden
            commentMapper.updateById(comment);
            
            // 发送系统通知给作者
            notifyService.sendNotify(comment.getUserId(), "content_reported", comment.getId(),
                "您的评论因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。");
        }

        Report report = new Report();
        report.setReporterId(userId);
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReason(request.getReason());
        report.setStatus(0); // Pending
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        
        this.save(report);
    }

    @Override
    public IPage<ReportVO> getReports(Integer page, Integer pageSize, Integer status) {
        Page<Report> reportPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreatedAt);
        
        this.page(reportPage, wrapper);
        
        return reportPage.convert(this::convertToVO);
    }
    
    private ReportVO convertToVO(Report report) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setReporterId(report.getReporterId());
        vo.setTargetType(report.getTargetType());
        vo.setTargetId(report.getTargetId());
        vo.setReason(report.getReason());
        vo.setStatus(report.getStatus());
        vo.setCreatedAt(report.getCreatedAt());
        
        User reporter = userMapper.selectById(report.getReporterId());
        if (reporter != null) {
            vo.setReporterName(reporter.getNickname());
        }
        
        if ("POST".equalsIgnoreCase(report.getTargetType())) {
            Post post = postMapper.selectById(report.getTargetId());
            if (post != null) {
                vo.setTargetContent(post.getTitle());
                vo.setFullContent(post.getTitle() + "\n\n" + post.getContent());
                vo.setPostId(post.getId());
                vo.setImages(post.getImages());
            } else {
                vo.setTargetContent("已删除的内容");
                vo.setFullContent("内容已删除");
                vo.setPostId(report.getTargetId()); // Fallback to targetId
            }
        } else if ("COMMENT".equalsIgnoreCase(report.getTargetType())) {
            com.cosforum.entity.Comment comment = commentMapper.selectById(report.getTargetId());
            if (comment != null) {
                String content = comment.getContent();
                vo.setFullContent(content);
                if (content != null && content.length() > 50) {
                    content = content.substring(0, 50) + "...";
                }
                vo.setTargetContent(content);
                vo.setPostId(comment.getPostId());
            } else {
                vo.setTargetContent("已删除的内容");
                vo.setFullContent("内容已删除");
                // Cannot determine postId if comment is deleted and not stored in report
            }
        }
        
        return vo;
    }

    @Override
    @Transactional
    public void processReport(Long reportId, Integer action, String remark) {
        Report report = this.getById(reportId);
        if (report == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        
        if ("POST".equalsIgnoreCase(report.getTargetType())) {
            Post post = postMapper.selectById(report.getTargetId());
            if (post != null) {
                if (action == 1) { // Restore / Dismiss Report
                    post.setAuditStatus(1); // Approved
                    post.setStatus(0); // Normal
                    postMapper.updateById(post);
                    
                    // Notify reporter (Report Rejected)
                    notifyService.sendNotify(report.getReporterId(), "report_result", report.getId(), 
                        "您对作品《" + post.getTitle() + "》的举报已处理。结果：举报无效，内容已恢复。");
                        
                    // Notify author (Content Restored)
                    notifyService.sendNotify(post.getAuthorId(), "content_restored", post.getId(),
                        "您的作品《" + post.getTitle() + "》经审核无违规，已恢复显示。");
                        
                    // 核心修复：同步更新申诉状态为“已通过”
                    Appeal appealUpdate = new Appeal();
                    appealUpdate.setStatus(1); // 已通过
                    appealUpdate.setHandleReason("举报已由管理员忽略，内容恢复正常");
                    appealUpdate.setHandledAt(LocalDateTime.now());
                    appealMapper.update(appealUpdate, new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getType, "post")
                            .eq(Appeal::getTargetId, post.getId())
                            .eq(Appeal::getStatus, 0)); // 仅处理待处理的
                        
                } else if (action == 2) { // Confirm Report / Take Down (Soft)
                    post.setAuditStatus(2); // Rejected
                    post.setStatus(1); // Taken Down
                    post.setAuditReason(remark != null ? remark : "被举报并确认违规");
                    postMapper.updateById(post);
                    
                    // Notify reporter (Report Accepted)
                    notifyService.sendNotify(report.getReporterId(), "report_result", report.getId(), 
                        "您对作品《" + post.getTitle() + "》的举报已处理。结果：举报属实，内容已下架。感谢您的反馈。");
                        
                    // Notify author (Content Removed)
                    notifyService.sendNotify(post.getAuthorId(), "content_removed", post.getId(),
                        "您的作品《" + post.getTitle() + "》因违规已被下架。原因：" + (remark != null ? remark : "违反社区规定"));

                    // 核心修复：同步更新申诉状态为“已驳回”
                    Appeal appealUpdate = new Appeal();
                    appealUpdate.setStatus(2); // 已驳回
                    appealUpdate.setHandleReason("举报已确认属实，申诉驳回。原因：" + (remark != null ? remark : "内容违规"));
                    appealUpdate.setHandledAt(LocalDateTime.now());
                    appealMapper.update(appealUpdate, new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getType, "post")
                            .eq(Appeal::getTargetId, post.getId())
                            .eq(Appeal::getStatus, 0));
                } else if (action == 3) { // Physical Delete
                    // 物理删除：直接调用 adminService
                    adminService.deleteViolationPost(post.getId());
                    
                    // Notify reporter
                    notifyService.sendNotify(report.getReporterId(), "report_result", report.getId(), 
                        "您对作品的举报已处理。结果：举报属实，违规内容已物理删除。感谢您的反馈。");
                    
                    // 核心修复：同步更新申诉状态为“已驳回”
                    Appeal appealUpdate = new Appeal();
                    appealUpdate.setStatus(2); // 已驳回
                    appealUpdate.setHandleReason("举报已确认属实且内容严重违规，内容已物理删除，申诉驳回。");
                    appealUpdate.setHandledAt(LocalDateTime.now());
                    appealMapper.update(appealUpdate, new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getType, "post")
                            .eq(Appeal::getTargetId, post.getId())
                            .eq(Appeal::getStatus, 0));
                }
            }
        } else if ("COMMENT".equalsIgnoreCase(report.getTargetType())) {
            com.cosforum.entity.Comment comment = commentMapper.selectById(report.getTargetId());
            if (comment != null) {
                if (action == 1) { // Restore / Dismiss Report
                    comment.setStatus(0); // Normal
                    commentMapper.updateById(comment);
                    
                    // Notify reporter
                    notifyService.sendNotify(report.getReporterId(), "report_result", report.getId(), 
                        "您对评论的举报已处理。结果：举报无效，内容已恢复。");
                        
                    // Notify author
                    notifyService.sendNotify(comment.getUserId(), "content_restored", comment.getId(),
                        "您的评论经审核无违规，已恢复显示。");
                        
                    // 核心修复：同步更新申诉状态为“已通过”
                    Appeal appealUpdate = new Appeal();
                    appealUpdate.setStatus(1); // 已通过
                    appealUpdate.setHandleReason("举报已由管理员忽略，评论恢复正常");
                    appealUpdate.setHandledAt(LocalDateTime.now());
                    appealMapper.update(appealUpdate, new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getType, "comment")
                            .eq(Appeal::getTargetId, comment.getId())
                            .eq(Appeal::getStatus, 0));
                        
                } else if (action == 2) { // Confirm Report / Delete
                    comment.setStatus(2); // Deleted
                    commentMapper.updateById(comment);
                    
                    // Notify reporter
                    notifyService.sendNotify(report.getReporterId(), "report_result", report.getId(), 
                        "您对评论的举报已处理。结果：举报属实，内容已删除。感谢您的反馈。");
                        
                    // Notify author
                    notifyService.sendNotify(comment.getUserId(), "content_removed", comment.getId(),
                        "您的评论因违规已被删除。原因：" + (remark != null ? remark : "违反社区规定"));

                    // 核心修复：同步更新申诉状态为“已驳回”
                    Appeal appealUpdate = new Appeal();
                    appealUpdate.setStatus(2); // 已驳回
                    appealUpdate.setHandleReason("举报已确认属实，申诉驳回。原因：" + (remark != null ? remark : "内容违规"));
                    appealUpdate.setHandledAt(LocalDateTime.now());
                    appealMapper.update(appealUpdate, new LambdaQueryWrapper<Appeal>()
                            .eq(Appeal::getType, "comment")
                            .eq(Appeal::getTargetId, comment.getId())
                            .eq(Appeal::getStatus, 0));
                }
            }
        }
        
        report.setStatus(1); // Processed
        this.updateById(report);
    }
}
