package com.cqut.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/** 发布/编辑帖子时的入参（标题、价格、图片 URL 等）。 */
@Data
public class ProductPublishDTO {
    /** 帖子类型：1 出售 2 求购 */
    @NotNull(message = "请选择帖子类型")
    private Integer type;

    @NotNull(message = "分类不能为空")
    private Integer categoryId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多100字")
    private String title;

    private String description;

    /** 出售必填；求购选填（期望价，空表示面议） */
    @DecimalMin(value = "0", message = "价格不能为负")
    private BigDecimal price;

    private BigDecimal originalPrice;
    /** 闲置物品交易位置，如“南苑3舍楼下” */
    private String itemLocation;
    private String coverImage;
    private String images;  // 多图逗号分隔
}
