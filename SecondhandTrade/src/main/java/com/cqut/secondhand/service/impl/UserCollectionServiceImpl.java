package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.UserCollection;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.UserCollectionMapper;
import com.cqut.secondhand.service.UserCollectionService;
import com.cqut.secondhand.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link com.cqut.secondhand.service.UserCollectionService} 实现。
 */
@Service
public class UserCollectionServiceImpl implements UserCollectionService {

    @Autowired
    private UserCollectionMapper userCollectionMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> add(Long userId, Long productId) {
        long c = userCollectionMapper.selectCount(
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getUserId, userId)
                        .eq(UserCollection::getProductId, productId)
        );
        if (c > 0) return ResultVO.badRequest("已收藏过");
        UserCollection uc = new UserCollection();
        uc.setUserId(userId);
        uc.setProductId(productId);
        userCollectionMapper.insert(uc);
        return ResultVO.success("收藏成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> remove(Long userId, Long productId) {
        userCollectionMapper.delete(
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getUserId, userId)
                        .eq(UserCollection::getProductId, productId)
        );
        return ResultVO.success("已取消收藏");
    }

    @Override
    public IPage<?> myCollectionPage(Page<?> page, Long userId) {
        IPage<UserCollection> ucPage = userCollectionMapper.selectPage(
                (Page<UserCollection>) page,
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getUserId, userId)
                        .orderByDesc(UserCollection::getCreateTime)
        );
        List<Long> productIds = ucPage.getRecords().stream().map(UserCollection::getProductId).collect(Collectors.toList());
        if (productIds.isEmpty()) {
            return ucPage;
        }
        List<Product> products = productMapper.selectBatchIds(productIds);
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));
        List<Map<String, Object>> list = ucPage.getRecords().stream().map(uc -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", uc.getId());
            m.put("productId", uc.getProductId());
            m.put("createTime", uc.getCreateTime());
            Product p = productMap.get(uc.getProductId());
            if (p != null) {
                m.put("product", p);
            }
            return m;
        }).collect(Collectors.toList());
        Page<Map<String, Object>> result = new Page<>(ucPage.getCurrent(), ucPage.getSize(), ucPage.getTotal());
        result.setRecords(list);
        return result;
    }

    @Override
    public boolean isCollected(Long userId, Long productId) {
        return userCollectionMapper.selectCount(
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getUserId, userId)
                        .eq(UserCollection::getProductId, productId)
        ) > 0;
    }
}
