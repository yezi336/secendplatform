package com.cqut.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cqut.secondhand.entity.ProductMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/** 商品留言：BaseMapper + 收件箱/已读等自定义 SQL。 */
@Mapper
public interface ProductMessageMapper extends BaseMapper<ProductMessage> {
    /**
     * 留言收件箱：帖主收到的留言 OR 他人回复我（父留言作者为本人）的回复；不含本人发送的留言。
     */
    @Select("SELECT pm.id, pm.product_id AS productId, pm.user_id AS userId, pm.content, pm.create_time AS createTime, " +
            "p.title AS productTitle, p.user_id AS productOwnerId " +
            "FROM product_message pm " +
            "JOIN product p ON p.id = pm.product_id " +
            "WHERE pm.user_id <> #{userId} AND ( " +
            "  p.user_id = #{userId} " +
            "  OR (pm.parent_message_id IS NOT NULL AND EXISTS ( " +
            "    SELECT 1 FROM product_message par WHERE par.id = pm.parent_message_id AND par.user_id = #{userId} " +
            "  )) " +
            ") ORDER BY pm.create_time DESC")
    List<Map<String, Object>> listMessagesForInbox(@Param("userId") Long userId);

    @Select("SELECT COUNT(DISTINCT pm.id) FROM product_message pm " +
            "INNER JOIN product p ON p.id = pm.product_id " +
            "LEFT JOIN product_message par ON par.id = pm.parent_message_id " +
            "WHERE pm.user_id <> #{ownerId} AND ( " +
            "  (p.user_id = #{ownerId} AND IFNULL(pm.owner_read, 0) = 0) " +
            "  OR (par.user_id = #{ownerId} AND IFNULL(pm.parent_author_read, 0) = 0) " +
            ")")
    Long countUnreadForInbox(@Param("ownerId") Long ownerId);

    @Update("UPDATE product_message pm INNER JOIN product p ON p.id = pm.product_id SET pm.owner_read = 1 " +
            "WHERE p.user_id = #{ownerId} AND pm.user_id <> p.user_id")
    int markOwnerReadForInbox(@Param("ownerId") Long ownerId);

    @Update("UPDATE product_message pm INNER JOIN product_message par ON par.id = pm.parent_message_id " +
            "SET pm.parent_author_read = 1 WHERE par.user_id = #{userId} AND pm.user_id <> #{userId}")
    int markParentAuthorReadForInbox(@Param("userId") Long userId);
}
