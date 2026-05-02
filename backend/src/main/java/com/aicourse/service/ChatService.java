package com.aicourse.service;

public interface ChatService {
    String chat(String message, String sessionId, Long userId);
}
