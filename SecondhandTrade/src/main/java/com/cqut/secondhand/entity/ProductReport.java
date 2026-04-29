package com.cqut.secondhand.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 帖子举报记录：用户可对帖子提交举报，管理员审核处理。
 */
@Data
@TableName("product_report")
public class ProductReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long reporterId;
    private String reason;
    private String detail;
    /** 0 待审核 1 已确认违规 2 不违规 */
    private Integer status;
    private Long reviewAdminId;
    private String reviewNote;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

