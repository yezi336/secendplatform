package com.cqut.secondhand.service.impl;

import com.cqut.secondhand.entity.PrivateMessage;
import com.cqut.secondhand.mapper.PrivateMessageMapper;
import com.cqut.secondhand.service.ChatService;
import com.cqut.secondhand.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * {@link com.cqut.secondhand.service.ChatService} 实现。
 */
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private PrivateMessageMapper privateMessageMapper;

    @Override
    public List<Map<String, Object>> listThreads(Long userId) {
        return privateMessageMapper.listThreads(userId);
    }

    @Override
    public List<PrivateMessage> listMessages(Long userId, Long partnerId) {
        return privateMessageMapper.listMessages(userId, partnerId);
    }

    @Override
    public ResultVO<?> sendMessage(Long userId, Long receiverId, String content) {
        if (receiverId == null) return ResultVO.badRequest("接收者不能为空");
        if (userId != null && receiverId.equals(userId)) return ResultVO.badRequest("不能给自己私信");
        if (!StringUtils.hasText(content) || content.length() > 500) {
            return ResultVO.badRequest("消息内容需为1-500字");
        }

        PrivateMessage msg = new PrivateMessage();
        msg.setSenderId(userId);
        msg.setReceiverId(receiverId);
        msg.setContent(content.trim());
        msg.setReceiverRead(0);
        privateMessageMapper.insert(msg);
        return ResultVO.success("发送成功");
    }

    @Override
    public void markConversationRead(Long userId, Long partnerId) {
        if (userId == null || partnerId == null) return;
        privateMessageMapper.markReadFromSender(userId, partnerId);
    }

    @Override
    public long countUnread(Long userId) {
        if (userId == null) return 0;
        Long n = privateMessageMapper.countUnread(userId);
        return n == null ? 0 : n;
    }
}

