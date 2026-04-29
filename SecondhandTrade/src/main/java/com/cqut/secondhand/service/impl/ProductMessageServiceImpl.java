package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.ProductMessage;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.ProductMessageMapper;
import com.cqut.secondhand.service.ProductMessageService;
import com.cqut.secondhand.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * {@link com.cqut.secondhand.service.ProductMessageService} 实现。
 */
@Service
public class ProductMessageServiceImpl implements ProductMessageService {

    @Autowired
    private ProductMessageMapper productMessageMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    public ResultVO<?> add(Long productId, Long userId, String content, Long parentMessageId) {
        if (!StringUtils.hasText(content) || content.length() > 500) {
            return ResultVO.badRequest("留言内容1-500字");
        }
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return ResultVO.notFound("帖子不存在");
        }
        ProductMessage parent = null;
        if (parentMessageId != null) {
            parent = productMessageMapper.selectById(parentMessageId);
            if (parent == null) {
                return ResultVO.notFound("被回复的留言不存在");
            }
            if (!parent.getProductId().equals(productId)) {
                return ResultVO.badRequest("被回复的留言不属于该商品");
            }
        }
        ProductMessage msg = new ProductMessage();
        msg.setProductId(productId);
        msg.setUserId(userId);
        msg.setParentMessageId(parentMessageId);
        msg.setContent(content.trim());
        msg.setOwnerRead(product.getUserId().equals(userId) ? 1 : 0);
        if (parentMessageId == null) {
            msg.setParentAuthorRead(1);
        } else {
            boolean replyToSelf = parent != null && parent.getUserId().equals(userId);
            msg.setParentAuthorRead(replyToSelf ? 1 : 0);
        }
        productMessageMapper.insert(msg);
        return ResultVO.success(parentMessageId == null ? "留言成功" : "回复成功");
    }

    @Override
    public List<ProductMessage> listByProductId(Long productId) {
        return productMessageMapper.selectList(
                new LambdaQueryWrapper<ProductMessage>()
                        .eq(ProductMessage::getProductId, productId)
                        .orderByDesc(ProductMessage::getCreateTime)
        );
    }

    @Override
    public List<Map<String, Object>> listForOwner(Long ownerUserId) {
        return productMessageMapper.listMessagesForInbox(ownerUserId);
    }

    @Override
    public ResultVO<?> reply(Long ownerUserId, Long messageId, String content) {
        if (messageId == null) {
            return ResultVO.badRequest("留言ID不能为空");
        }
        if (!StringUtils.hasText(content) || content.length() > 500) {
            return ResultVO.badRequest("回复内容1-500字");
        }

        ProductMessage origin = productMessageMapper.selectById(messageId);
        if (origin == null) {
            return ResultVO.notFound("留言不存在");
        }

        Product product = productMapper.selectById(origin.getProductId());
        if (product == null) {
            return ResultVO.notFound("帖子不存在");
        }
        if (!product.getUserId().equals(ownerUserId)) {
            return ResultVO.forbidden("无权限回复该留言");
        }

        ProductMessage reply = new ProductMessage();
        reply.setProductId(origin.getProductId());
        reply.setUserId(ownerUserId);
        reply.setParentMessageId(messageId); // 作为该留言的回复
        reply.setContent(content.trim());
        reply.setOwnerRead(1);
        reply.setParentAuthorRead(origin.getUserId().equals(ownerUserId) ? 1 : 0);
        productMessageMapper.insert(reply);
        return ResultVO.success("回复成功");
    }

    @Override
    public long countUnreadForOwner(Long ownerUserId) {
        if (ownerUserId == null) return 0;
        Long n = productMessageMapper.countUnreadForInbox(ownerUserId);
        return n == null ? 0 : n;
    }

    @Override
    public void markAllReadForOwner(Long ownerUserId) {
        if (ownerUserId == null) return;
        productMessageMapper.markOwnerReadForInbox(ownerUserId);
        productMessageMapper.markParentAuthorReadForInbox(ownerUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> deleteOwn(Long userId, Long messageId) {
        if (messageId == null) {
            return ResultVO.badRequest("留言ID不能为空");
        }
        ProductMessage msg = productMessageMapper.selectById(messageId);
        if (msg == null) {
            return ResultVO.notFound("留言不存在");
        }
        if (!msg.getUserId().equals(userId)) {
            return ResultVO.forbidden("只能删除自己的留言");
        }
        long childCount = productMessageMapper.selectCount(
                new LambdaQueryWrapper<ProductMessage>().eq(ProductMessage::getParentMessageId, messageId));
        if (childCount > 0) {
            return ResultVO.badRequest("该留言下已有回复，无法删除");
        }
        productMessageMapper.deleteById(messageId);
        return ResultVO.success("已删除");
    }
}
