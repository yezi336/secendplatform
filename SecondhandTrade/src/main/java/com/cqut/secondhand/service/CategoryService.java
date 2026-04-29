package com.cqut.secondhand.service;

import com.cqut.secondhand.entity.Category;

import java.util.List;

/**
 * 商品分类：下拉列表等只读查询。
 */
public interface CategoryService {
    List<Category> listAll();
}
