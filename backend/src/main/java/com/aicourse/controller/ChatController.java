package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.ChatHistory;
import com.aicourse.service.ChatHistoryService;
import com.aicourse.service.ChatService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatHistoryService chatHistoryService;

    @PostMapping("/send")
    public Result<Map<String, String>> sendMessage(
            @RequestBody Map<String, String> request,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        String message = request.get("message");
        String sessionId = request.get("sessionId");

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = java.util.UUID.randomUUID().toString();
        }

        String response = chatService.chat(message, sessionId, userId);

        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        result.put("sessionId", sessionId);
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<List<ChatHistory>> getHistory(
            @RequestParam(required = false) String sessionId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return Result.success(new ArrayList<>());
        }

        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId);
        if (sessionId != null && !sessionId.isEmpty()) {
            wrapper.eq(ChatHistory::getSessionId, sessionId);
        }
        wrapper.orderByAsc(ChatHistory::getCreateTime);

        List<ChatHistory> history = chatHistoryService.list(wrapper);
        return Result.success(history);
    }

    @DeleteMapping("/history")
    public Result<Void> clearHistory(
            @RequestParam(required = false) String sessionId,
            @RequestAttribute("userId") Long userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId);
        if (sessionId != null && !sessionId.isEmpty()) {
            wrapper.eq(ChatHistory::getSessionId, sessionId);
        }
        chatHistoryService.remove(wrapper);
        return Result.success();
    }
}
