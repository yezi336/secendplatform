package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.dto.ProductPublishDTO;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.mapper.ProductMapper;
import com.cqut.secondhand.mapper.UserMapper;
import com.cqut.secondhand.service.ProductService;
import com.cqut.secondhand.vo.ResultVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * {@link com.cqut.secondhand.service.ProductService} 实现。
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public IPage<Product> list(Page<Product> page, Integer type, Integer categoryId, String keyword, Integer status) {
        LambdaQueryWrapper<Product> q = new LambdaQueryWrapper<>();
        if (type != null) q.eq(Product::getType, type);
        if (categoryId != null) q.eq(Product::getCategoryId, categoryId);
        if (status != null) q.eq(Product::getStatus, status);
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(Product::getTitle, keyword).or().like(Product::getDescription, keyword));
        }
        q.orderByDesc(Product::getCreateTime);
        IPage<Product> pageResult = productMapper.selectPage(page, q);
        fillSellerForProducts(pageResult.getRecords());
        return pageResult;
    }

    private void fillSellerForProducts(List<Product> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        List<Long> userIds = records.stream()
                .map(Product::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> map = users.stream().collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        for (Product pr : records) {
            User u = map.get(pr.getUserId());
            if (u != null) {
                pr.setSellerUsername(u.getUsername());
                pr.setSellerAvatarUrl(u.getAvatarUrl());
            }
        }
    }

    @Override
    public ResultVO<?> getDetail(Long id, Long userId) {
        Product p = productMapper.selectById(id);
        if (p == null) return ResultVO.notFound("商品不存在");
        if (p.getStatus() != null && p.getStatus() == 0) {
            if (userId == null || !userId.equals(p.getUserId())) {
                return ResultVO.badRequest("商品已下架");
            }
        }
        p.setViewCount(p.getViewCount() == null ? 1 : p.getViewCount() + 1);
        productMapper.updateById(p);

        Map<String, Object> data = new HashMap<>();
        data.put("product", p);
        User seller = userMapper.selectById(p.getUserId());
        if (seller != null) {
            Map<String, Object> sellerInfo = new HashMap<>();
            sellerInfo.put("id", seller.getId());
            sellerInfo.put("username", seller.getUsername());
            sellerInfo.put("avatarUrl", seller.getAvatarUrl());
            data.put("seller", sellerInfo);
        }
        return ResultVO.success(data);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> publish(Long userId, ProductPublishDTO dto) {
        if (dto.getType() == null || (dto.getType() != 1 && dto.getType() != 2)) {
            return ResultVO.badRequest("请选择帖子类型：出售或求购");
        }
        if (dto.getType() == 1 && dto.getPrice() == null) {
            return ResultVO.badRequest("出售帖请填写出售价");
        }
        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        p.setUserId(userId);
        p.setType(dto.getType());
        p.setStatus(1);
        p.setViewCount(0);
        if (p.getPrice() == null) p.setPrice(null); // 求购可选
        productMapper.insert(p);
        return ResultVO.success("发布成功", p);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> update(Long id, Long userId, ProductPublishDTO dto) {
        Product p = productMapper.selectById(id);
        if (p == null) return ResultVO.notFound("商品不存在");
        if (!p.getUserId().equals(userId)) return ResultVO.forbidden("无权限修改");
        BeanUtils.copyProperties(dto, p);
        p.setId(id);
        // 编辑后视为重新发布（确保回到在售/有效状态）
        p.setStatus(1);
        productMapper.updateById(p);
        return ResultVO.success("更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updateStatus(Long id, Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1 && status != 2)) {
            return ResultVO.badRequest("状态须为 0（下架）、1（在售/有效）或 2（已售/已解决）");
        }
        Product p = productMapper.selectById(id);
        if (p == null) return ResultVO.notFound("商品不存在");
        if (!p.getUserId().equals(userId)) return ResultVO.forbidden("无权限修改");
        p.setStatus(status);
        productMapper.updateById(p);
        return ResultVO.success("状态已更新");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> remove(Long id, Long userId) {
        Product p = productMapper.selectById(id);
        if (p == null) return ResultVO.notFound("商品不存在");
        if (!p.getUserId().equals(userId)) return ResultVO.forbidden("无权限删除");
        p.setStatus(0);
        productMapper.updateById(p);
        return ResultVO.success("已下架");
    }

    @Override
    public IPage<Product> listByUserId(Page<Product> page, Long userId, Integer status) {
        LambdaQueryWrapper<Product> q = new LambdaQueryWrapper<>();
        q.eq(Product::getUserId, userId);
        if (status != null) {
            q.eq(Product::getStatus, status);
        }
        q.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(page, q);
    }
}
