package com.cqut.secondhand.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品详情页公开留言（可带 parent 形成线程）。
 */
@Data
@TableName("product_message")
public class ProductMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long userId;
    private Long parentMessageId;
    private String content;
    /** 帖主是否已读访客留言：0 未读 1 已读 */
    private Integer ownerRead;
    /** 被回复人是否已读该条回复（存在 parent_message_id 且回复者非被回复人时为 0 未读） */
    private Integer parentAuthorRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
