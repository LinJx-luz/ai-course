package com.aicourse.service;

import java.util.List;

public interface LlmService {

    String chat(String systemPrompt, String userMessage, List<Message> history);

    class Message {
        private String role;
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }
}
