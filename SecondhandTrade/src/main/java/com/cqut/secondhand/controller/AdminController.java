package com.cqut.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.UserMapper;
import com.cqut.secondhand.service.ProductReportService;
import com.cqut.secondhand.service.UserService;
import com.cqut.secondhand.util.AuthUtil;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员后台接口：举报审核、用户管理、帖子管理、统计看板。
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "管理员接口", description = "举报管理、用户管理、帖子管理")
public class AdminController {

    @Autowired
    private ProductReportService productReportService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    @Operation(summary = "管理员看板数据")
    public ResultVO<?> dashboard(HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        Map<String, Object> d = new HashMap<>();
        d.put("totalUsers", userMapper.selectCount(new LambdaQueryWrapper<>()));
        d.put("activeUsers", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getStatus, 1)));
        d.put("totalProducts", productMapper.selectCount(new LambdaQueryWrapper<>()));
        d.put("activeProducts", productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        d.put("reportedProducts", productReportService.adminGroupedList(null, null).size());
        return ResultVO.success(d);
    }

    @GetMapping("/reports")
    @Operation(summary = "管理员-举报聚合列表（按帖子）")
    public ResultVO<?> reportList(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        return ResultVO.success(productReportService.adminGroupedList(status, keyword));
    }

    @GetMapping("/reports/{productId}")
    @Operation(summary = "管理员-某帖子举报详情")
    public ResultVO<?> reportDetails(@PathVariable Long productId, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        return ResultVO.success(productReportService.adminReportDetails(productId));
    }

    @PostMapping("/reports/{reportId}/review")
    @Operation(summary = "管理员审核举报")
    public ResultVO<?> reviewReport(@PathVariable Long reportId,
                                    @RequestBody Map<String, Object> body,
                                    HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        Long adminId = AuthUtil.getUserId(request);
        Integer status = body.get("status") == null ? null : Integer.valueOf(body.get("status").toString());
        String reviewNote = body.get("reviewNote") == null ? null : body.get("reviewNote").toString();
        String action = body.get("action") == null ? "none" : body.get("action").toString();
        return productReportService.adminReview(adminId, reportId, status, reviewNote, action);
    }

    @PostMapping("/reports/batch-review")
    @Operation(summary = "管理员批量审核举报")
    public ResultVO<?> batchReview(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        Long adminId = AuthUtil.getUserId(request);
        Object idsObj = body.get("reportIds");
        if (!(idsObj instanceof java.util.List)) return ResultVO.badRequest("reportIds格式错误");
        java.util.List<?> raw = (java.util.List<?>) idsObj;
        java.util.List<Long> ids = new java.util.ArrayList<>();
        for (Object x : raw) ids.add(Long.valueOf(String.valueOf(x)));
        Integer status = body.get("status") == null ? null : Integer.valueOf(body.get("status").toString());
        String reviewNote = body.get("reviewNote") == null ? null : body.get("reviewNote").toString();
        String action = body.get("action") == null ? "none" : body.get("action").toString();
        return productReportService.adminBatchReview(adminId, ids, status, reviewNote, action);
    }

    @GetMapping("/report-logs")
    @Operation(summary = "管理员-举报处理日志")
    public ResultVO<?> reportLogs(@RequestParam(required = false) Long productId, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        return ResultVO.success(productReportService.adminReportLogs(productId));
    }

    @GetMapping("/users")
    @Operation(summary = "管理员-用户列表")
    public ResultVO<?> users(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "20") Integer pageSize,
                             @RequestParam(required = false) String keyword,
                             HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getStudentId, keyword)
                    .or().like(User::getPhone, keyword));
        }
        q.orderByDesc(User::getCreateTime);
        Page<User> p = new Page<>(pageNum, pageSize);
        IPage<User> page = userMapper.selectPage(p, q);
        return ResultVO.success(page);
    }

    @PostMapping("/users/{userId}/status")
    @Operation(summary = "管理员-启用/禁用用户")
    public ResultVO<?> updateUserStatus(@PathVariable Long userId,
                                        @RequestBody Map<String, Object> body,
                                        HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        Integer status = body.get("status") == null ? null : Integer.valueOf(body.get("status").toString());
        return userService.updateUserStatus(userId, status);
    }

    @GetMapping("/products")
    @Operation(summary = "管理员-帖子列表")
    public ResultVO<?> products(@RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "20") Integer pageSize,
                                @RequestParam(required = false) Integer status,
                                @RequestParam(required = false) String keyword,
                                HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        LambdaQueryWrapper<Product> q = new LambdaQueryWrapper<>();
        if (status != null) q.eq(Product::getStatus, status);
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.and(w -> w.like(Product::getTitle, keyword).or().like(Product::getDescription, keyword));
        }
        q.orderByDesc(Product::getCreateTime);
        Page<Product> p = new Page<>(pageNum, pageSize);
        return ResultVO.success(productMapper.selectPage(p, q));
    }

    @DeleteMapping("/products/{productId}")
    @Operation(summary = "管理员-下架帖子")
    public ResultVO<?> offShelfProduct(@PathVariable Long productId, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) return ResultVO.forbidden("仅管理员可访问");
        Product p = productMapper.selectById(productId);
        if (p == null) return ResultVO.notFound("帖子不存在");
        p.setStatus(0);
        productMapper.updateById(p);
        return ResultVO.success("已下架");
    }
}

