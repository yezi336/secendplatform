package com.cqut.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cqut.secondhand.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/** 私信：BaseMapper + 线程列表、未读等自定义 SQL。 */
@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {

    /**
     * 我的私信线程列表（最后一条消息内容 + 时间，按最后活跃倒序）
     */
    @Select("SELECT u.id AS partnerId, u.username AS username, u.phone AS phone, u.avatar_url AS avatarUrl, " +
            "pm.content AS lastMessage, pm.create_time AS lastTime, " +
            "SUM(CASE WHEN m.receiver_id = #{userId} AND IFNULL(m.receiver_read, 0) = 0 THEN 1 ELSE 0 END) AS unreadCount " +
            "FROM ( " +
            "  SELECT CASE WHEN sender_id = #{userId} THEN receiver_id ELSE sender_id END AS pid, MAX(id) AS mid " +
            "  FROM private_message WHERE sender_id = #{userId} OR receiver_id = #{userId} " +
            "  GROUP BY CASE WHEN sender_id = #{userId} THEN receiver_id ELSE sender_id END " +
            ") t " +
            "JOIN user u ON u.id = t.pid " +
            "JOIN private_message pm ON pm.id = t.mid " +
            "JOIN private_message m ON ((m.sender_id = #{userId} AND m.receiver_id = t.pid) OR (m.sender_id = t.pid AND m.receiver_id = #{userId})) " +
            "GROUP BY u.id, u.username, u.phone, u.avatar_url, pm.content, pm.create_time " +
            "ORDER BY pm.create_time DESC")
    List<Map<String, Object>> listThreads(@Param("userId") Long userId);

    /**
     * 获取两人之间的私信消息（按时间升序）
     */
    @Select("SELECT id, sender_id AS senderId, receiver_id AS receiverId, content, create_time AS createTime " +
            "FROM private_message " +
            "WHERE (sender_id = #{userId} AND receiver_id = #{partnerId}) " +
            "   OR (sender_id = #{partnerId} AND receiver_id = #{userId}) " +
            "ORDER BY create_time ASC")
    List<PrivateMessage> listMessages(@Param("userId") Long userId, @Param("partnerId") Long partnerId);

    @Update("UPDATE private_message SET receiver_read = 1 WHERE receiver_id = #{receiverId} AND sender_id = #{senderId}")
    int markReadFromSender(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    @Select("SELECT COUNT(*) FROM private_message WHERE receiver_id = #{userId} AND IFNULL(receiver_read, 0) = 0")
    Long countUnread(@Param("userId") Long userId);
}

