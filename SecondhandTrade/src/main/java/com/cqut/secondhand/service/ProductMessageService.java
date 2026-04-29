package com.cqut.secondhand.service;

import com.cqut.secondhand.entity.ProductMessage;
import com.cqut.secondhand.vo.ResultVO;

import java.util.List;
import java.util.Map;

/**
 * 商品下公开留言：回复、楼主视角列表、未读计数等。
 */
public interface ProductMessageService {
    ResultVO<?> add(Long productId, Long userId, String content, Long parentMessageId);
    List<ProductMessage> listByProductId(Long productId);
    List<Map<String, Object>> listForOwner(Long ownerUserId);
    ResultVO<?> reply(Long ownerUserId, Long messageId, String content);

    long countUnreadForOwner(Long ownerUserId);

    void markAllReadForOwner(Long ownerUserId);

    ResultVO<?> deleteOwn(Long userId, Long messageId);
}
