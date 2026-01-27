package com.cosforum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cosforum.dto.AppealRequest;
import com.cosforum.dto.AppealResponse;

public interface AppealService {
    /**
     * 创建申诉
     */
    Long createAppeal(Long userId, AppealRequest request);

    /**
     * 获取我的申诉列表
     */
    IPage<AppealResponse> getMyAppeals(Long userId, Integer page, Integer pageSize);

    /**
     * 获取申诉详情
     */
    AppealResponse getAppealDetail(Long appealId, Long userId);
}
