package com.cqut.secondhand.service;

import com.cqut.secondhand.entity.PrivateMessage;
import com.cqut.secondhand.vo.ResultVO;

import java.util.List;
import java.util.Map;

/**
 * 私信：会话列表、消息记录、发送、未读。
 */
public interface ChatService {
    List<Map<String, Object>> listThreads(Long userId);

    List<PrivateMessage> listMessages(Long userId, Long partnerId);

    ResultVO<?> sendMessage(Long userId, Long receiverId, String content);

    void markConversationRead(Long userId, Long partnerId);

    long countUnread(Long userId);
}

