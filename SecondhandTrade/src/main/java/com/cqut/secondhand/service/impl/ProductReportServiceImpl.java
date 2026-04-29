package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.ProductReportLog;
import com.cqut.secondhand.entity.ProductReport;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.ProductReportLogMapper;
import com.cqut.secondhand.mapper.ProductReportMapper;
import com.cqut.secondhand.mapper.UserMapper;
import com.cqut.secondhand.service.ProductReportService;
import com.cqut.secondhand.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子举报业务实现。
 */
@Service
@Slf4j
public class ProductReportServiceImpl implements ProductReportService {

    @Autowired
    private ProductReportMapper productReportMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ProductReportLogMapper productReportLogMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> submit(Long reporterId, Long productId, String reason, String detail) {
        if (reporterId == null) return ResultVO.unauthorized("请先登录");
        if (productId == null) return ResultVO.badRequest("帖子ID不能为空");
        if (!StringUtils.hasText(reason)) return ResultVO.badRequest("请选择举报理由");

        Product p = productMapper.selectById(productId);
        if (p == null) return ResultVO.notFound("帖子不存在");
        if (Objects.equals(p.getUserId(), reporterId)) return ResultVO.badRequest("不能举报自己的帖子");

        ProductReport report = new ProductReport();
        report.setProductId(productId);
        report.setReporterId(reporterId);
        report.setReason(reason.trim());
        report.setDetail(detail == null ? null : detail.trim());
        report.setStatus(0);
        productReportMapper.insert(report);
        return ResultVO.success("举报已提交，管理员将尽快处理");
    }

    @Override
    public List<Map<String, Object>> myReports(Long reporterId) {
        if (reporterId == null) return Collections.emptyList();
        List<ProductReport> list = productReportMapper.selectList(
                new LambdaQueryWrapper<ProductReport>()
                        .eq(ProductReport::getReporterId, reporterId)
                        .orderByDesc(ProductReport::getCreateTime)
        );
        return enrichReports(list);
    }

    @Override
    public List<Map<String, Object>> adminGroupedList(Integer status, String keyword) {
        LambdaQueryWrapper<ProductReport> q = new LambdaQueryWrapper<>();
        if (status != null) q.eq(ProductReport::getStatus, status);
        q.orderByDesc(ProductReport::getCreateTime);
        List<ProductReport> reports = productReportMapper.selectList(q);

        Map<Long, List<ProductReport>> byProduct = reports.stream()
                .collect(Collectors.groupingBy(ProductReport::getProductId));

        List<Long> pids = new ArrayList<>(byProduct.keySet());
        if (pids.isEmpty()) return Collections.emptyList();
        Map<Long, Product> productMap = productMapper.selectBatchIds(pids).stream()
                .collect(Collectors.toMap(Product::getId, x -> x, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<Long, List<ProductReport>> e : byProduct.entrySet()) {
            Long productId = e.getKey();
            Product p = productMap.get(productId);
            if (p == null) continue;
            if (StringUtils.hasText(keyword)) {
                String k = keyword.trim();
                if (!(String.valueOf(productId).contains(k) || (p.getTitle() != null && p.getTitle().contains(k)))) {
                    continue;
                }
            }
            List<ProductReport> rows = e.getValue();
            long pending = rows.stream().filter(r -> Integer.valueOf(0).equals(r.getStatus())).count();
            long violated = rows.stream().filter(r -> Integer.valueOf(1).equals(r.getStatus())).count();
            long rejected = rows.stream().filter(r -> Integer.valueOf(2).equals(r.getStatus())).count();
            ProductReport latest = rows.stream().max(Comparator.comparing(ProductReport::getCreateTime)).orElse(null);

            Map<String, Object> item = new HashMap<>();
            item.put("productId", productId);
            item.put("productTitle", p.getTitle());
            item.put("productStatus", p.getStatus());
            item.put("reportCount", rows.size());
            item.put("pendingCount", pending);
            item.put("violatedCount", violated);
            item.put("rejectedCount", rejected);
            item.put("latestCreateTime", latest == null ? null : latest.getCreateTime());
            out.add(item);
        }
        out.sort((a, b) -> String.valueOf(b.get("latestCreateTime")).compareTo(String.valueOf(a.get("latestCreateTime"))));
        return out;
    }

    @Override
    public List<Map<String, Object>> adminReportDetails(Long productId) {
        if (productId == null) return Collections.emptyList();
        List<ProductReport> reports = productReportMapper.selectList(
                new LambdaQueryWrapper<ProductReport>()
                        .eq(ProductReport::getProductId, productId)
                        .orderByDesc(ProductReport::getCreateTime)
        );
        return enrichReports(reports);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> adminReview(Long adminId, Long reportId, Integer status, String reviewNote, String action) {
        if (adminId == null) return ResultVO.unauthorized("请先登录");
        if (reportId == null) return ResultVO.badRequest("举报ID不能为空");
        if (status == null || (status != 1 && status != 2)) return ResultVO.badRequest("审核状态必须为1(违规)或2(不违规)");

        ProductReport report = productReportMapper.selectById(reportId);
        if (report == null) return ResultVO.notFound("举报记录不存在");
        Integer oldStatus = report.getStatus();
        report.setStatus(status);
        report.setReviewAdminId(adminId);
        report.setReviewNote(reviewNote);
        productReportMapper.updateById(report);

        // action: none | off_shelf | delete
        if ("off_shelf".equals(action) || "delete".equals(action)) {
            Product p = productMapper.selectById(report.getProductId());
            if (p != null) {
                p.setStatus(0);
                productMapper.updateById(p);
            }
        }

        saveLogSafely(adminId, report.getId(), report.getProductId(), oldStatus, status, action, reviewNote);
        return ResultVO.success("审核成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> adminBatchReview(Long adminId, List<Long> reportIds, Integer status, String reviewNote, String action) {
        if (adminId == null) return ResultVO.unauthorized("请先登录");
        if (reportIds == null || reportIds.isEmpty()) return ResultVO.badRequest("请选择举报记录");
        if (status == null || (status != 1 && status != 2)) return ResultVO.badRequest("审核状态必须为1(违规)或2(不违规)");
        int success = 0;
        for (Long reportId : reportIds) {
            ProductReport report = productReportMapper.selectById(reportId);
            if (report == null) continue;
            Integer oldStatus = report.getStatus();
            report.setStatus(status);
            report.setReviewAdminId(adminId);
            report.setReviewNote(reviewNote);
            productReportMapper.updateById(report);
            if ("off_shelf".equals(action) || "delete".equals(action)) {
                Product p = productMapper.selectById(report.getProductId());
                if (p != null) {
                    p.setStatus(0);
                    productMapper.updateById(p);
                }
            }
            saveLogSafely(adminId, report.getId(), report.getProductId(), oldStatus, status, action, reviewNote);
            success++;
        }
        return ResultVO.success("批量处理完成，共处理 " + success + " 条");
    }

    @Override
    public List<Map<String, Object>> adminReportLogs(Long productId) {
        try {
            LambdaQueryWrapper<ProductReportLog> q = new LambdaQueryWrapper<>();
            if (productId != null) q.eq(ProductReportLog::getProductId, productId);
            q.orderByDesc(ProductReportLog::getCreateTime);
            List<ProductReportLog> logs = productReportLogMapper.selectList(q);
            if (logs.isEmpty()) return Collections.emptyList();
            Set<Long> adminIds = logs.stream().map(ProductReportLog::getAdminId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Long, User> adminMap = adminIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(new ArrayList<>(adminIds)).stream().collect(Collectors.toMap(User::getId, x -> x, (a, b) -> a));
            List<Map<String, Object>> out = new ArrayList<>();
            for (ProductReportLog log : logs) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", log.getId());
                m.put("reportId", log.getReportId());
                m.put("productId", log.getProductId());
                m.put("adminId", log.getAdminId());
                User a = adminMap.get(log.getAdminId());
                m.put("adminName", a == null ? null : a.getUsername());
                m.put("oldStatus", log.getOldStatus());
                m.put("newStatus", log.getNewStatus());
                m.put("action", log.getAction());
                m.put("note", log.getNote());
                m.put("createTime", log.getCreateTime());
                out.add(m);
            }
            return out;
        } catch (Exception e) {
            log.warn("读取举报处理日志失败，已降级为空列表: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private void saveLog(Long adminId, Long reportId, Long productId, Integer oldStatus, Integer newStatus, String action, String note) {
        ProductReportLog log = new ProductReportLog();
        log.setReportId(reportId);
        log.setProductId(productId);
        log.setAdminId(adminId);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setAction(action == null ? "none" : action);
        log.setNote(note);
        productReportLogMapper.insert(log);
    }

    private void saveLogSafely(Long adminId, Long reportId, Long productId, Integer oldStatus, Integer newStatus, String action, String note) {
        try {
            saveLog(adminId, reportId, productId, oldStatus, newStatus, action, note);
        } catch (Exception e) {
            // 日志写入失败不应阻断核心审核流程（常见于未执行日志表迁移）
            log.warn("写入举报处理日志失败，已忽略: {}", e.getMessage());
        }
    }

    private List<Map<String, Object>> enrichReports(List<ProductReport> reports) {
        if (reports == null || reports.isEmpty()) return Collections.emptyList();
        Set<Long> userIds = reports.stream().map(ProductReport::getReporterId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> productIds = reports.stream().map(ProductReport::getProductId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> adminIds = reports.stream().map(ProductReport::getReviewAdminId).filter(Objects::nonNull).collect(Collectors.toSet());
        userIds.addAll(adminIds);

        Map<Long, User> users = userIds.isEmpty() ? Collections.emptyMap() :
                userMapper.selectBatchIds(new ArrayList<>(userIds)).stream().collect(Collectors.toMap(User::getId, x -> x, (a, b) -> a));
        Map<Long, Product> products = productIds.isEmpty() ? Collections.emptyMap() :
                productMapper.selectBatchIds(new ArrayList<>(productIds)).stream().collect(Collectors.toMap(Product::getId, x -> x, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (ProductReport r : reports) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("productId", r.getProductId());
            m.put("reason", r.getReason());
            m.put("detail", r.getDetail());
            m.put("status", r.getStatus());
            m.put("reviewNote", r.getReviewNote());
            m.put("createTime", r.getCreateTime());
            m.put("updateTime", r.getUpdateTime());
            User reporter = users.get(r.getReporterId());
            m.put("reporterId", r.getReporterId());
            m.put("reporterName", reporter == null ? ("用户#" + r.getReporterId()) : reporter.getUsername());
            User admin = users.get(r.getReviewAdminId());
            m.put("reviewAdminId", r.getReviewAdminId());
            m.put("reviewAdminName", admin == null ? null : admin.getUsername());
            Product p = products.get(r.getProductId());
            m.put("productTitle", p == null ? null : p.getTitle());
            m.put("productStatus", p == null ? null : p.getStatus());
            out.add(m);
        }
        return out;
    }
}

