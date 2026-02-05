package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cosforum.dto.ReportCreateRequest;
import com.cosforum.entity.Report;
import com.cosforum.vo.ReportVO;

public interface ReportService extends IService<Report> {
    void createReport(Long userId, ReportCreateRequest request);
    IPage<ReportVO> getReports(Integer page, Integer pageSize, Integer status);
    void processReport(Long reportId, Integer action, String remark); // action: 1 restore, 2 delete/punish
}
