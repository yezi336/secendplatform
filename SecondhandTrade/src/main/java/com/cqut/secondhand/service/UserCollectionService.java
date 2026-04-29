package com.cqut.secondhand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.vo.ResultVO;

/**
 * 用户收藏商品：增删、分页、是否已收藏。
 */
public interface UserCollectionService {
    ResultVO<?> add(Long userId, Long productId);
    ResultVO<?> remove(Long userId, Long productId);
    IPage<?> myCollectionPage(Page<?> page, Long userId);
    boolean isCollected(Long userId, Long productId);
}
