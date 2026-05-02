package com.aicourse.service.impl;

import com.aicourse.service.ImageGenerationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Primary
@Service
public class ImageGenerationServiceImpl implements ImageGenerationService {

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String API_URL = "https://api.moonvy.com/api/text2image";
    
    private static final Map<String, String> styleMap = new ConcurrentHashMap<>();
    
    static {
        styleMap.put("写实", "realistic");
        styleMap.put("动漫", "anime");
        styleMap.put("插画", "illustration");
        styleMap.put("油画", "oil painting");
        styleMap.put("素描", "sketch");
        styleMap.put("水彩", "watercolor");
        styleMap.put("3D", "3d render");
        styleMap.put("像素风", "pixel art");
        styleMap.put("赛博朋克", "cyberpunk");
        styleMap.put("复古", "vintage");
    }

    @Override
    public String generateImage(String prompt) {
        return generateImage(prompt, 512, 512);
    }

    @Override
    public String generateImage(String prompt, Integer width, Integer height) {
        try {
            String processedPrompt = processPrompt(prompt);
            
            RequestBody requestBody = new FormBody.Builder()
                    .add("prompt", processedPrompt)
                    .add("width", String.valueOf(width))
                    .add("height", String.valueOf(height))
                    .add("num", "1")
                    .build();

            Request request = new Request.Builder()
                    .url(API_URL)
                    .post(requestBody)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    return generateFallbackImage(prompt);
                }

                String responseBody = response.body().string();
                String imageUrl = parseResponse(responseBody);
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    return imageUrl;
                }
                return generateFallbackImage(prompt);
            }
        } catch (Exception e) {
            return generateFallbackImage(prompt);
        }
    }

    private String generateFallbackImage(String prompt) {
        int seed = Math.abs(prompt.hashCode() % 1000);
        return "https://picsum.photos/seed/" + seed + "/512/512";
    }

    private String processPrompt(String prompt) {
        String processed = prompt.trim();
        
        for (Map.Entry<String, String> entry : styleMap.entrySet()) {
            if (processed.contains(entry.getKey())) {
                processed = processed.replace(entry.getKey(), entry.getValue());
            }
        }
        
        if (!processed.toLowerCase().contains("style") && !processed.toLowerCase().contains("风格")) {
            processed += ", digital art, high quality";
        }
        
        return processed;
    }

    private String parseResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        
        if (root.has("status") && root.get("status").asText().equals("success")) {
            if (root.has("data") && root.get("data").has("url")) {
                return root.get("data").get("url").asText();
            }
        }
        
        if (root.has("message")) {
            throw new RuntimeException("API错误: " + root.get("message").asText());
        }
        
        throw new RuntimeException("解析响应失败");
    }
}
