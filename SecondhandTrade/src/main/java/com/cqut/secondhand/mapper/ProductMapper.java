package com.cqut.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cqut.secondhand.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/** 商品表 MyBatis-Plus Mapper。 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
