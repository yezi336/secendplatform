package com.cqut.secondhand.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品/帖子表：标题、价格、图片、状态、分类等。
 */
@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 帖子类型：1 出售二手 2 求购 */
    private Integer type;
    private Integer categoryId;
    private String title;
    private String description;
    /** 出售价 或 求购期望价（求购可为空表示面议） */
    private BigDecimal price;
    private BigDecimal originalPrice;
    /** 闲置物品位置（交易地点）。数据库未迁移时忽略该字段，避免首页查询报错。 */
    @TableField(exist = false)
    private String itemLocation;
    private String coverImage;
    private String images;
    private Integer status;  // 0下架/关闭 1在售/有效 2已售/已解决
    private Integer viewCount;

    /** 列表展示用：发帖人昵称（非表字段） */
    @TableField(exist = false)
    private String sellerUsername;
    /** 列表展示用：发帖人头像（非表字段） */
    @TableField(exist = false)
    private String sellerAvatarUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
