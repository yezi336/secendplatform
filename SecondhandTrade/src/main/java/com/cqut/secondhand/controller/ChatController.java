package com.cqut.secondhand.controller;

import com.cqut.secondhand.service.ChatService;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 私信接口：会话列表、发消息、未读数等。
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "私信接口", description = "用户之间的私信聊天")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/threads")
    @Operation(summary = "私信线程列表")
    public ResultVO<?> threads(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        List<Map<String, Object>> list = chatService.listThreads(userId);
        return ResultVO.success(list);
    }

    @GetMapping("/messages")
    @Operation(summary = "获取与某人的私信消息")
    public ResultVO<?> messages(
            @RequestParam Long receiverId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        List<?> list = chatService.listMessages(userId, receiverId);
        return ResultVO.success(list);
    }

    @PostMapping("/messages/send")
    @Operation(summary = "发送私信消息")
    public ResultVO<?> sendMessage(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");

        Object receiverObj = body.get("receiverId");
        Object contentObj = body.get("content");
        Long receiverId = receiverObj != null ? Long.valueOf(receiverObj.toString()) : null;
        String content = contentObj != null ? contentObj.toString() : null;

        return chatService.sendMessage(userId, receiverId, content);
    }

    @PostMapping("/messages/read")
    @Operation(summary = "将某会话中对方发来的私信标为已读")
    public ResultVO<?> markRead(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Object pid = body.get("partnerId");
        if (pid == null) return ResultVO.badRequest("partnerId不能为空");
        Long partnerId = Long.valueOf(pid.toString());
        chatService.markConversationRead(userId, partnerId);
        return ResultVO.success("ok");
    }
}

