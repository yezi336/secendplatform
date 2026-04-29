package com.cqut.secondhand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.vo.ResultVO;

/**
 * 订单/交易：创建订单、分页查询、状态与卖家处理。
 */
public interface TradeOrderService {
    ResultVO<?> create(Long buyerId, Long productId, String remark);
    IPage<?> myOrders(Page<?> page, Long userId, Integer role, Integer status);  // role: 0全部 1我买的 2我卖的；status 可选
    ResultVO<?> updateStatus(Long orderId, Long userId, Integer status);

    /**
     * 卖家处理待确认订单：sold=确认已售并标记商品已售；delist=下架帖子并关闭意向；cancel=仅关闭意向
     */
    ResultVO<?> sellerHandle(Long orderId, Long sellerId, String outcome);

    /** 卖家在私信中生成“购买链接订单”，指定买家与帖子 */
    ResultVO<?> createBySeller(Long sellerId, Long buyerId, Long productId, String remark);

    /** 买家模拟支付：成功后订单完成、帖子自动标记已售 */
    ResultVO<?> pay(Long buyerId, Long orderId);

    /** 订单详情：买家/卖家/管理员可查看 */
    ResultVO<?> detail(Long viewerId, Long orderId);
}
