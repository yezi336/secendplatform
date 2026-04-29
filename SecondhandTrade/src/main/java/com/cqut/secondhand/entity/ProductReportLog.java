package com.cqut.secondhand.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报处理日志：记录每次审核动作，便于追溯。
 */
@Data
@TableName("product_report_log")
public class ProductReportLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reportId;
    private Long productId;
    private Long adminId;
    private Integer oldStatus;
    private Integer newStatus;
    /** none | off_shelf | delete */
    private String action;
    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

