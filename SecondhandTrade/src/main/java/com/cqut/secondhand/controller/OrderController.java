package com.cqut.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.service.TradeOrderService;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 订单接口：创建、列表、状态更新等与交易相关的 REST。
 */
@RestController
@RequestMapping("/api/order")
@Tag(name = "订单/交易接口", description = "交易状态管理")
public class OrderController {

    @Autowired
    private TradeOrderService tradeOrderService;

    @PostMapping("/create")
    @Operation(summary = "创建订单/购买意向")
    public ResultVO<?> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Long productId = body.get("productId") != null ? Long.valueOf(body.get("productId").toString()) : null;
        String remark = body.get("remark") != null ? body.get("remark").toString() : null;
        return tradeOrderService.create(userId, productId, remark);
    }

    @GetMapping("/my")
    @Operation(summary = "我的订单")
    public ResultVO<IPage<?>> myOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Page<Object> page = new Page<>(pageNum, pageSize);
        return ResultVO.success(tradeOrderService.myOrders(page, userId, role == null ? 0 : role, status));
    }

    @PostMapping("/create-by-seller")
    @Operation(summary = "卖家创建购买链接订单", description = "在私信中生成购买链接，指定买家与帖子")
    public ResultVO<?> createBySeller(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Long buyerId = body.get("buyerId") != null ? Long.valueOf(body.get("buyerId").toString()) : null;
        Long productId = body.get("productId") != null ? Long.valueOf(body.get("productId").toString()) : null;
        String remark = body.get("remark") != null ? body.get("remark").toString() : null;
        return tradeOrderService.createBySeller(userId, buyerId, productId, remark);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "订单详情")
    public ResultVO<?> detail(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return tradeOrderService.detail(userId, orderId);
    }

    @PostMapping("/{orderId}/pay")
    @Operation(summary = "模拟支付确认购买", description = "买家打开购买链接后确认支付，订单完成且帖子变为已售")
    public ResultVO<?> pay(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return tradeOrderService.pay(userId, orderId);
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "更新订单状态")
    public ResultVO<?> updateStatus(@PathVariable Long orderId, @RequestParam Integer status, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return tradeOrderService.updateStatus(orderId, userId, status);
    }

    @PostMapping("/{orderId}/seller-handle")
    @Operation(summary = "卖家处理购买意向", description = "outcome: sold=确认已售 | delist=下架帖子 | cancel=仅取消意向")
    public ResultVO<?> sellerHandle(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        String outcome = body.get("outcome") != null ? body.get("outcome").toString() : null;
        return tradeOrderService.sellerHandle(orderId, userId, outcome);
    }
}
