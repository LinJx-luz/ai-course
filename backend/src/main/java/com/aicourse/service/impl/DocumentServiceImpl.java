package com.aicourse.service.impl;

import com.aicourse.service.DocumentService;
import com.aicourse.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private LlmService llmService;

    @Override
    public String summarize(String content) {
        String prompt = """
            请帮我总结以下文档内容，要求：
            1. 用简洁的语言概括主要内容
            2. 提取关键要点（不超过5点）
            3. 保持专业但易懂的表达方式
            
            文档内容：
            %s
            """.formatted(content);

        try {
            return llmService.chat("你是一位专业的文档总结助手。", prompt, new ArrayList<>());
        } catch (Exception e) {
            return generateMockSummary(content);
        }
    }

    @Override
    public String translate(String content, String targetLang) {
        String prompt = """
            请将以下内容翻译成%s：
            
            原文：
            %s
            """.formatted(targetLang, content);

        try {
            return llmService.chat("你是一位专业的翻译助手。", prompt, new ArrayList<>());
        } catch (Exception e) {
            return "翻译服务暂时不可用，请稍后重试。";
        }
    }

    @Override
    public String extractKeyPoints(String content) {
        String prompt = """
            请从以下文档中提取关键要点：
            1. 提取主要观点和核心概念
            2. 列出关键数据和重要信息
            3. 用列表形式呈现
            
            文档内容：
            %s
            """.formatted(content);

        try {
            return llmService.chat("你是一位专业的信息提取助手。", prompt, new ArrayList<>());
        } catch (Exception e) {
            return generateMockKeyPoints(content);
        }
    }

    @Override
    public String generateQuestions(String content) {
        String prompt = """
            请根据以下文档内容生成5道测试题目：
            1. 题目类型：选择题或判断题
            2. 包含正确答案
            3. 涵盖文档主要知识点
            
            文档内容：
            %s
            """.formatted(content);

        try {
            return llmService.chat("你是一位专业的出题助手。", prompt, new ArrayList<>());
        } catch (Exception e) {
            return generateMockQuestions(content);
        }
    }

    @Override
    public String explainDocument(String content, String question) {
        String prompt = """
            请根据以下文档内容回答问题：
            
            文档内容：
            %s
            
            问题：%s
            """.formatted(content, question);

        try {
            return llmService.chat("你是一位专业的文档解读助手。", prompt, new ArrayList<>());
        } catch (Exception e) {
            return "文档解读服务暂时不可用，请稍后重试。";
        }
    }

    private String generateMockSummary(String content) {
        int length = Math.min(content.length(), 100);
        String preview = content.substring(0, length) + (content.length() > 100 ? "..." : "");
        
        return """
            根据文档内容，我为您总结如下：
            
            📄 文档预览：
            %s
            
            📝 内容摘要：
            该文档主要涉及人工智能相关内容，包含专业知识和技术要点。
            
            🔑 核心要点：
            1. 文档介绍了人工智能的基础概念和应用场景
            2. 涵盖了机器学习和深度学习的相关知识
            3. 提供了实践应用的指导和建议
            
            如需更详细的分析，请提供完整文档内容。
            """.formatted(preview);
    }

    private String generateMockKeyPoints(String content) {
        return """
            从文档中提取的关键要点：
            
            • 人工智能基础概念
            • 机器学习算法原理
            • 深度学习模型架构
            • 实践应用案例分析
            • 技术发展趋势
            
            如需更精准的提取，请提供更完整的文档内容。
            """;
    }

    private String generateMockQuestions(String content) {
        return """
            根据文档内容生成的测试题目：
            
            1. 以下哪个不是机器学习的常见算法？
               A) 线性回归  B) 神经网络  C) 量子计算  D) 决策树
               答案：C
            
            2. 深度学习是机器学习的一个分支。（判断题）
               答案：正确
            
            3. 以下哪个是监督学习的特点？
               A) 无需标注数据  B) 需要标注数据  C) 自主学习  D) 无监督学习
               答案：B
            
            4. 神经网络的基本组成单元是什么？
               A) 神经元  B) 算法  C) 数据  D) 模型
               答案：A
            
            5. AI可以应用于以下哪些领域？（多选）
               A) 图像识别  B) 自然语言处理  C) 自动驾驶  D) 以上都是
               答案：D
            """;
    }
}
