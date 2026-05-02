package com.aicourse.service.impl;

import com.aicourse.service.LlmService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MockLlmService implements LlmService {

    private static final Map<String, String> KNOWLEDGE_BASE = new HashMap<>();

    static {
        KNOWLEDGE_BASE.put("人工智能", "人工智能（Artificial Intelligence，简称AI）是计算机科学的一个分支，旨在研究和开发能够模拟、延伸和扩展人类智能的理论、方法、技术和应用系统。人工智能的主要研究领域包括：机器学习、深度学习、自然语言处理、计算机视觉、专家系统等。");
        KNOWLEDGE_BASE.put("机器学习", "机器学习（Machine Learning）是人工智能的核心研究领域之一，它使计算机系统能够从数据中自动学习和改进，而无需进行明确的编程。主要类型包括：\n1. 监督学习：使用标记数据进行训练\n2. 无监督学习：从未标记数据中发现模式\n3. 强化学习：通过与环境交互学习最优策略");
        KNOWLEDGE_BASE.put("深度学习", "深度学习（Deep Learning）是机器学习的一个子领域，它使用多层神经网络来学习数据的层次化表示。深度学习在图像识别、语音识别、自然语言处理等领域取得了突破性进展。常见的深度学习模型包括：CNN（卷积神经网络）、RNN（循环神经网络）、Transformer等。");
        KNOWLEDGE_BASE.put("知识图谱", "知识图谱（Knowledge Graph）是一种结构化的知识表示方法，它使用图的形式来表示实体之间的关系。知识图谱由节点（实体）和边（关系）组成，广泛应用于搜索引擎、问答系统、推荐系统等领域。");
        KNOWLEDGE_BASE.put("神经网络", "神经网络（Neural Network）是一种模拟人脑神经元结构的计算模型。它由输入层、隐藏层和输出层组成，每个神经元接收输入信号，经过激活函数处理后输出结果。");
        KNOWLEDGE_BASE.put("大语言模型", "大语言模型（Large Language Model，LLM）是一类基于Transformer架构的深度学习模型，通过在海量文本数据上进行预训练，学习语言的统计规律和知识。代表模型包括GPT系列、BERT、LLaMA、Qwen等。");
        KNOWLEDGE_BASE.put("监督学习", "监督学习是机器学习中最常见的类型，它使用带有标签的训练数据来学习输入到输出的映射关系。常见的监督学习算法包括：线性回归、逻辑回归、决策树、支持向量机、神经网络等。");
        KNOWLEDGE_BASE.put("无监督学习", "无监督学习使用没有标签的数据来发现数据中的隐藏模式和结构。主要应用包括：聚类（如K-means）、降维（如PCA）、关联规则挖掘、异常检测等。");
        KNOWLEDGE_BASE.put("强化学习", "强化学习（Reinforcement Learning）是一种通过与环境交互来学习最优策略的机器学习方法。核心概念包括：智能体、环境、状态、动作、奖励。");
        KNOWLEDGE_BASE.put("python", "Python是人工智能领域最流行的编程语言之一。它具有简洁易读的语法、丰富的科学计算库（如NumPy、Pandas）和机器学习框架（如TensorFlow、PyTorch）。");
        KNOWLEDGE_BASE.put("tensorflow", "TensorFlow是Google开发的开源机器学习框架，支持深度学习模型的构建、训练和部署。");
        KNOWLEDGE_BASE.put("pytorch", "PyTorch是Facebook开发的开源深度学习框架，以其动态计算图和Python风格的API著称。");
    }

    @Override
    public String chat(String systemPrompt, String userMessage, List<Message> history) {
        String lowerMessage = userMessage.toLowerCase();

        for (Map.Entry<String, String> entry : KNOWLEDGE_BASE.entrySet()) {
            if (lowerMessage.contains(entry.getKey().toLowerCase())) {
                return entry.getValue();
            }
        }

        if (containsGreeting(lowerMessage)) {
            return "你好！我是AI课程助教，很高兴为你服务。你可以问我关于人工智能、机器学习、深度学习、知识图谱等方面的问题，我会尽力为你解答。";
        }

        if (containsCodeRequest(lowerMessage)) {
            return generateCodeExample(userMessage);
        }

        if (containsHowToLearn(lowerMessage)) {
            return "建议的学习路径：\n1. 首先学习人工智能概论，了解AI的基本概念和发展历史\n2. 然后学习Python编程基础\n3. 接着学习机器学习的基本原理和常用算法\n4. 深入学习深度学习和神经网络\n5. 最后了解大语言模型等前沿技术\n\n建议边学边练，多动手实践！";
        }

        return "这是一个很好的问题！作为AI课程助教，我主要可以帮你解答以下方面的问题：\n\n" +
                "- 人工智能基础概念\n" +
                "- 机器学习算法原理\n" +
                "- 深度学习与神经网络\n" +
                "- 知识图谱技术\n" +
                "- 大语言模型\n" +
                "- Python编程与代码示例\n\n" +
                "请尝试问我这些方面的问题，我会尽力为你解答！";
    }

    private boolean containsGreeting(String message) {
        String[] greetings = {"你好", "hello", "hi", "您好", "早上好", "下午好", "晚上好"};
        for (String greeting : greetings) {
            if (message.contains(greeting)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsCodeRequest(String message) {
        String[] keywords = {"代码", "示例", "实现", "写一个", "编程", "code", "example"};
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsHowToLearn(String message) {
        String[] keywords = {"怎么学", "如何学", "学习路径", "学习建议", "从哪里开始"};
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String generateCodeExample(String message) {
        if (message.contains("线性回归") || message.contains("linear regression")) {
            return "这是一个使用Python实现简单线性回归的示例：\n\n```python\nimport numpy as np\nfrom sklearn.linear_model import LinearRegression\n\n# 准备数据\nX = np.array([[1], [2], [3], [4], [5]])\ny = np.array([2, 4, 6, 8, 10])\n\n# 创建并训练模型\nmodel = LinearRegression()\nmodel.fit(X, y)\n\n# 预测\nprediction = model.predict([[6]])\nprint(f'预测结果: {prediction[0]}')\n```\n\n这个例子展示了如何使用scikit-learn库实现线性回归。";
        }

        if (message.contains("神经网络") || message.contains("neural network")) {
            return "这是一个使用PyTorch构建简单神经网络的示例：\n\n```python\nimport torch\nimport torch.nn as nn\n\n# 定义神经网络\nclass SimpleNN(nn.Module):\n    def __init__(self):\n        super().__init__()\n        self.fc1 = nn.Linear(10, 20)\n        self.fc2 = nn.Linear(20, 1)\n        self.relu = nn.ReLU()\n    \n    def forward(self, x):\n        x = self.relu(self.fc1(x))\n        return self.fc2(x)\n\n# 创建模型\nmodel = SimpleNN()\nprint(model)\n```\n\n这是一个简单的两层神经网络结构。";
        }

        return "请告诉我你想要什么类型的代码示例，比如：\n" +
                "- 线性回归示例\n" +
                "- 神经网络示例\n" +
                "- 数据处理示例\n\n" +
                "我会为你提供相应的代码示例。";
    }
}
