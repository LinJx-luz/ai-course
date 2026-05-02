package com.aicourse.service;

public interface DocumentService {

    String summarize(String content);
    
    String translate(String content, String targetLang);
    
    String extractKeyPoints(String content);
    
    String generateQuestions(String content);
    
    String explainDocument(String content, String question);
}
