package com.aicourse.service.impl;

import com.aicourse.config.AiConfig;
import com.aicourse.service.LlmService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Primary
public class LlmServiceImpl implements LlmService {

    private static final Logger logger = LoggerFactory.getLogger(LlmServiceImpl.class);

    @Autowired
    private AiConfig aiConfig;

    private final MockLlmService mockLlmService = new MockLlmService();

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String chat(String systemPrompt, String userMessage, List<Message> history) {
        String provider = aiConfig.getProvider();

        try {
            switch (provider.toLowerCase()) {
                case "openai":
                    return chatWithOpenAI(systemPrompt, userMessage, history);
                case "qwen":
                case "tongyi":
                    return chatWithQwen(systemPrompt, userMessage, history);
                case "zhipu":
                case "glm":
                    return chatWithZhipu(systemPrompt, userMessage, history);
                case "deepseek":
                    return chatWithDeepSeek(systemPrompt, userMessage, history);
                case "ollama":
                    return chatWithOllama(systemPrompt, userMessage, history);
                default:
                    return mockLlmService.chat(systemPrompt, userMessage, history);
            }
        } catch (Exception e) {
            logger.error("LLM调用失败: {}", e.getMessage());
            return mockLlmService.chat(systemPrompt, userMessage, history);
        }
    }

    private String chatWithOpenAI(String systemPrompt, String userMessage, List<Message> history) throws Exception {
        String url = aiConfig.getBaseUrl() != null ? aiConfig.getBaseUrl() : "https://api.openai.com/v1/chat/completions";

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());

        ArrayNode messages = requestBody.putArray("messages");
        messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt));

        if (history != null) {
            for (Message msg : history) {
                messages.add(objectMapper.createObjectNode().put("role", msg.getRole()).put("content", msg.getContent()));
            }
        }

        messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userMessage));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiConfig.getApiKey());

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        JsonNode responseJson = objectMapper.readTree(response.getBody());
        return responseJson.path("choices").path(0).path("message").path("content").asText();
    }

    private String chatWithQwen(String systemPrompt, String userMessage, List<Message> history) throws Exception {
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        ObjectNode input = objectMapper.createObjectNode();
        ArrayNode messages = input.putArray("messages");
        messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt));

        if (history != null) {
            for (Message msg : history) {
                messages.add(objectMapper.createObjectNode().put("role", msg.getRole()).put("content", msg.getContent()));
            }
        }
        messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userMessage));

        ObjectNode parameters = objectMapper.createObjectNode();
        parameters.put("max_tokens", aiConfig.getMaxTokens());
        parameters.put("temperature", aiConfig.getTemperature());
        parameters.put("result_format", "message");

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiConfig.getModel() != null ? aiConfig.getModel() : "qwen-turbo");
        requestBody.set("input", input);
        requestBody.set("parameters", parameters);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiConfig.getApiKey());

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        JsonNode responseJson = objectMapper.readTree(response.getBody());
        return responseJson.path("output").path("choices").path(0).path("message").path("content").asText();
    }

    private String chatWithZhipu(String systemPrompt, String userMessage, List<Message> history) throws Exception {
        String url = "https://open.bigmodel.cn/api/paas/v4/chat/completions";

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiConfig.getModel() != null ? aiConfig.getModel() : "glm-4");
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());

        ArrayNode messages = requestBody.putArray("messages");
        messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt));

        if (history != null) {
            for (Message msg : history) {
                messages.add(objectMapper.createObjectNode().put("role", msg.getRole()).put("content", msg.getContent()));
            }
        }
        messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userMessage));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiConfig.getApiKey());

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        JsonNode responseJson = objectMapper.readTree(response.getBody());
        return responseJson.path("choices").path(0).path("message").path("content").asText();
    }

    private String chatWithDeepSeek(String systemPrompt, String userMessage, List<Message> history) throws Exception {
        String url = "https://api.deepseek.com/v1/chat/completions";

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiConfig.getModel() != null ? aiConfig.getModel() : "deepseek-chat");
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());

        ArrayNode messages = requestBody.putArray("messages");
        messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt));

        if (history != null) {
            for (Message msg : history) {
                messages.add(objectMapper.createObjectNode().put("role", msg.getRole()).put("content", msg.getContent()));
            }
        }
        messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userMessage));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiConfig.getApiKey());

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        JsonNode responseJson = objectMapper.readTree(response.getBody());
        return responseJson.path("choices").path(0).path("message").path("content").asText();
    }

    private String chatWithOllama(String systemPrompt, String userMessage, List<Message> history) throws Exception {
        String url = aiConfig.getBaseUrl() != null ? aiConfig.getBaseUrl() : "http://localhost:11434/api/chat";

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiConfig.getModel() != null ? aiConfig.getModel() : "qwen2:7b");
        requestBody.put("stream", false);

        ArrayNode messages = requestBody.putArray("messages");
        messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt));

        if (history != null) {
            for (Message msg : history) {
                messages.add(objectMapper.createObjectNode().put("role", msg.getRole()).put("content", msg.getContent()));
            }
        }
        messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userMessage));

        ObjectNode options = requestBody.putObject("options");
        options.put("temperature", aiConfig.getTemperature());
        options.put("num_predict", aiConfig.getMaxTokens());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        JsonNode responseJson = objectMapper.readTree(response.getBody());
        return responseJson.path("message").path("content").asText();
    }
}
