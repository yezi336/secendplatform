package com.cqut.secondhand.service;

import com.cqut.secondhand.vo.ResultVO;

import java.util.List;
import java.util.Map;

/**
 * 帖子举报：用户提交举报，管理员查看与审核处理。
 */
public interface ProductReportService {
    ResultVO<?> submit(Long reporterId, Long productId, String reason, String detail);

    List<Map<String, Object>> myReports(Long reporterId);

    List<Map<String, Object>> adminGroupedList(Integer status, String keyword);

    List<Map<String, Object>> adminReportDetails(Long productId);

    ResultVO<?> adminReview(Long adminId, Long reportId, Integer status, String reviewNote, String action);

    ResultVO<?> adminBatchReview(Long adminId, List<Long> reportIds, Integer status, String reviewNote, String action);

    List<Map<String, Object>> adminReportLogs(Long productId);
}

