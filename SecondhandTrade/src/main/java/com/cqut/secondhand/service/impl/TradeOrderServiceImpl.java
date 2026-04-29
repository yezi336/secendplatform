package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.TradeOrder;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.TradeOrderMapper;
import com.cqut.secondhand.service.TradeOrderService;
import com.cqut.secondhand.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * {@link com.cqut.secondhand.service.TradeOrderService} 实现。
 */
@Service
public class TradeOrderServiceImpl implements TradeOrderService {

    @Autowired
    private TradeOrderMapper tradeOrderMapper;
    @Autowired
    private ProductMapper productMapper;

    private static final AtomicInteger SEQ = new AtomicInteger(0);

    private String generateOrderNo() {
        return "T" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + String.format("%04d", SEQ.incrementAndGet() % 10000);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> create(Long buyerId, Long productId, String remark) {
        Product p = productMapper.selectById(productId);
        if (p == null) return ResultVO.notFound("帖子不存在");
        if (p.getType() != null && p.getType() == 2) return ResultVO.badRequest("求购帖请通过留言联系");
        if (p.getStatus() != 1) return ResultVO.badRequest("已下架或已售出");
        if (p.getUserId().equals(buyerId)) return ResultVO.badRequest("不能购买自己的商品");
        if (p.getPrice() == null) return ResultVO.badRequest("该帖未设置价格");
        LambdaQueryWrapper<TradeOrder> dup = new LambdaQueryWrapper<>();
        dup.eq(TradeOrder::getBuyerId, buyerId).eq(TradeOrder::getProductId, productId).eq(TradeOrder::getStatus, 0);
        if (tradeOrderMapper.selectCount(dup) > 0) {
            return ResultVO.badRequest("您已对该商品发起过购买意向，请通过私信与卖家沟通，或到「我的订单」查看");
        }
        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setProductId(productId);
        order.setSellerId(p.getUserId());
        order.setBuyerId(buyerId);
        order.setStatus(0);
        order.setPrice(p.getPrice());
        order.setRemark(remark);
        tradeOrderMapper.insert(order);
        // 不再自动标记已售；由卖家在订单中确认后更新商品状态
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        return ResultVO.success("已发起购买意向", data);
    }

    @Override
    public IPage<?> myOrders(Page<?> page, Long userId, Integer role, Integer status) {
        LambdaQueryWrapper<TradeOrder> q = new LambdaQueryWrapper<>();
        if (role == null || role == 0) {
            q.and(w -> w.eq(TradeOrder::getBuyerId, userId).or().eq(TradeOrder::getSellerId, userId));
        } else if (role == 1) {
            q.eq(TradeOrder::getBuyerId, userId);
        } else if (role == 2) {
            q.eq(TradeOrder::getSellerId, userId);
        } else {
            q.and(w -> w.eq(TradeOrder::getBuyerId, userId).or().eq(TradeOrder::getSellerId, userId));
        }
        if (status != null) {
            q.eq(TradeOrder::getStatus, status);
        }
        q.orderByDesc(TradeOrder::getCreateTime);
        IPage<TradeOrder> result = tradeOrderMapper.selectPage((Page<TradeOrder>) page, q);
        for (TradeOrder o : result.getRecords()) {
            Product pr = productMapper.selectById(o.getProductId());
            if (pr != null) o.setProductTitle(pr.getTitle());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> createBySeller(Long sellerId, Long buyerId, Long productId, String remark) {
        if (sellerId == null) return ResultVO.unauthorized("请先登录");
        if (buyerId == null) return ResultVO.badRequest("买家ID不能为空");
        if (productId == null) return ResultVO.badRequest("帖子ID不能为空");
        if (sellerId.equals(buyerId)) return ResultVO.badRequest("买家与卖家不能相同");
        Product p = productMapper.selectById(productId);
        if (p == null) return ResultVO.notFound("帖子不存在");
        if (!sellerId.equals(p.getUserId())) return ResultVO.forbidden("仅帖主可发送购买链接");
        if (p.getType() != null && p.getType() == 2) return ResultVO.badRequest("求购帖不支持生成购买链接");
        if (p.getStatus() != 1) return ResultVO.badRequest("帖子已下架或已售出");
        if (p.getPrice() == null) return ResultVO.badRequest("该帖未设置价格");

        // 避免重复生成待处理订单
        LambdaQueryWrapper<TradeOrder> dup = new LambdaQueryWrapper<>();
        dup.eq(TradeOrder::getBuyerId, buyerId)
                .eq(TradeOrder::getProductId, productId)
                .in(TradeOrder::getStatus, 0, 1);
        if (tradeOrderMapper.selectCount(dup) > 0) {
            return ResultVO.badRequest("该买家已存在进行中的购买意向/订单");
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setProductId(productId);
        order.setSellerId(sellerId);
        order.setBuyerId(buyerId);
        // 0 待处理：等待买家确认并支付（模拟）
        order.setStatus(0);
        order.setPrice(p.getPrice());
        order.setRemark(remark);
        tradeOrderMapper.insert(order);

        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("productId", productId);
        data.put("productTitle", p.getTitle());
        data.put("price", order.getPrice());
        return ResultVO.success("购买链接已生成", data);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> pay(Long buyerId, Long orderId) {
        if (buyerId == null) return ResultVO.unauthorized("请先登录");
        if (orderId == null) return ResultVO.badRequest("订单ID不能为空");
        TradeOrder order = tradeOrderMapper.selectById(orderId);
        if (order == null) return ResultVO.notFound("订单不存在");
        if (!buyerId.equals(order.getBuyerId())) return ResultVO.forbidden("仅买家可支付");
        if (order.getStatus() != null && order.getStatus() == 2) return ResultVO.badRequest("订单已完成");
        if (order.getStatus() != null && order.getStatus() == 3) return ResultVO.badRequest("订单已关闭");

        Product p = productMapper.selectById(order.getProductId());
        if (p == null) return ResultVO.notFound("帖子不存在");
        if (p.getStatus() != 1) return ResultVO.badRequest("帖子已下架或已售出，无法支付");

        // 模拟支付成功：订单完成 + 帖子标记已售
        order.setStatus(2);
        tradeOrderMapper.updateById(order);
        p.setStatus(2);
        productMapper.updateById(p);

        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("productId", order.getProductId());
        return ResultVO.success("支付成功，帖子已标记为已售", data);
    }

    @Override
    public ResultVO<?> detail(Long viewerId, Long orderId) {
        if (viewerId == null) return ResultVO.unauthorized("请先登录");
        if (orderId == null) return ResultVO.badRequest("订单ID不能为空");
        TradeOrder order = tradeOrderMapper.selectById(orderId);
        if (order == null) return ResultVO.notFound("订单不存在");
        if (!viewerId.equals(order.getBuyerId()) && !viewerId.equals(order.getSellerId())) {
            return ResultVO.forbidden("无权限查看");
        }
        Product p = productMapper.selectById(order.getProductId());
        if (p != null) order.setProductTitle(p.getTitle());
        return ResultVO.success(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updateStatus(Long orderId, Long userId, Integer status) {
        TradeOrder order = tradeOrderMapper.selectById(orderId);
        if (order == null) return ResultVO.notFound("订单不存在");
        if (!order.getSellerId().equals(userId) && !order.getBuyerId().equals(userId)) {
            return ResultVO.forbidden("无权限操作");
        }
        order.setStatus(status);
        tradeOrderMapper.updateById(order);
        return ResultVO.success("状态已更新");
    }

    /**
     * outcome: sold — 确认已成交，商品标记已售；delist — 下架帖子并取消意向；cancel — 仅取消意向（商品仍在上架）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> sellerHandle(Long orderId, Long sellerId, String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            return ResultVO.badRequest("请指定处理方式");
        }
        outcome = outcome.trim().toLowerCase();
        TradeOrder order = tradeOrderMapper.selectById(orderId);
        if (order == null) return ResultVO.notFound("订单不存在");
        if (!order.getSellerId().equals(sellerId)) {
            return ResultVO.forbidden("仅卖家可处理");
        }
        if (order.getStatus() != null && order.getStatus() != 0) {
            return ResultVO.badRequest("该意向已处理");
        }
        Product p = productMapper.selectById(order.getProductId());
        if (p == null) return ResultVO.notFound("帖子不存在");

        switch (outcome) {
            case "sold":
                order.setStatus(2);
                tradeOrderMapper.updateById(order);
                p.setStatus(2);
                productMapper.updateById(p);
                return ResultVO.success("已确认成交，帖子已标记为已售");
            case "delist":
                order.setStatus(3);
                tradeOrderMapper.updateById(order);
                p.setStatus(0);
                productMapper.updateById(p);
                return ResultVO.success("已下架帖子并关闭该购买意向");
            case "cancel":
                order.setStatus(3);
                tradeOrderMapper.updateById(order);
                return ResultVO.success("已关闭该购买意向");
            default:
                return ResultVO.badRequest("无效的处理方式");
        }
    }
}
