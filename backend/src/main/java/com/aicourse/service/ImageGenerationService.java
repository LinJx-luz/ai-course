package com.aicourse.service;

public interface ImageGenerationService {

    String generateImage(String prompt);
    
    String generateImage(String prompt, Integer width, Integer height);
}
