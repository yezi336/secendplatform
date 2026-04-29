package com.cqut.secondhand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.dto.ProductPublishDTO;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.vo.ResultVO;

/**
 * 商品（帖子）业务：分页列表、详情、发布编辑、状态变更。
 */
public interface ProductService {
    /** type: null=全部 1=出售 2=求购 */
    IPage<Product> list(Page<Product> page, Integer type, Integer categoryId, String keyword, Integer status);
    ResultVO<?> getDetail(Long id, Long userId);
    ResultVO<?> publish(Long userId, ProductPublishDTO dto);
    ResultVO<?> update(Long id, Long userId, ProductPublishDTO dto);
    /** 仅更新帖子状态：0 下架 1 在售/有效 2 已售/已解决 */
    ResultVO<?> updateStatus(Long id, Long userId, Integer status);
    ResultVO<?> remove(Long id, Long userId);
    IPage<Product> listByUserId(Page<Product> page, Long userId, Integer status);
}
