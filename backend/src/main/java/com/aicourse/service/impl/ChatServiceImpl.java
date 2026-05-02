package com.aicourse.service.impl;

import com.aicourse.entity.ChatHistory;
import com.aicourse.entity.KgKnowledgePoint;
import com.aicourse.entity.QuestionBank;
import com.aicourse.entity.StudyProgress;
import com.aicourse.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatHistoryService chatHistoryService;

    @Autowired
    private LlmService llmService;

    @Autowired
    private KgKnowledgePointService kgKnowledgePointService;

    @Autowired
    private QuestionBankService questionBankService;

    @Autowired
    private StudyProgressService studyProgressService;

    @Autowired
    private ImageGenerationService imageGenerationService;

    @Autowired
    private DocumentService documentService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    private static final String SYSTEM_PROMPT = "你是《人工智能基础》课程的AI助教，专门帮助学生学习和理解人工智能相关知识。\n" +
            "你的职责包括：\n" +
            "1. 解答人工智能、机器学习、深度学习、知识图谱等方面的问题\n" +
            "2. 提供Python编程和代码示例\n" +
            "3. 给出学习建议和学习路径指导\n" +
            "4. 用通俗易懂的语言解释复杂概念\n" +
            "5. 帮助分析代码问题和调试\n" +
            "6. 根据文字描述生成图片\n" +
            "7. 文档总结、翻译、提取要点\n\n" +
            "请用中文回答，保持专业但友好的语气。如果问题超出人工智能课程范围，请礼貌地说明。";

    private static final Pattern KNOWLEDGE_PATTERN = Pattern.compile("(什么是|解释|什么是\\s+|定义|概念|原理)\\s*(.+)");
    private static final Pattern CODE_PATTERN = Pattern.compile("(代码|编程|实现|写一个|示例|code|example)");
    private static final Pattern QUIZ_PATTERN = Pattern.compile("(题目|习题|练习|测试|quiz|question)");
    private static final Pattern PROGRESS_PATTERN = Pattern.compile("(进度|学习进度|完成|学习情况)");
    private static final Pattern KG_PATTERN = Pattern.compile("(知识图谱|知识点|知识|图谱)");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("(生成图片|画一张|画一个|图像|图片|生成图|绘图)");
    private static final Pattern DOCUMENT_PATTERN = Pattern.compile("(总结|翻译|提取要点|文档|摘要|关键点)");

    @Override
    public String chat(String message, String sessionId, Long userId) {
        String lowerMessage = message.toLowerCase();
        
        String response = processSpecialRequest(message, lowerMessage, userId);
        
        if (response != null) {
            saveHistory(userId, sessionId, message, response);
            return response;
        }

        List<LlmService.Message> history = new ArrayList<>();

        if (userId != null) {
            List<ChatHistory> chatHistory = chatHistoryService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ChatHistory>()
                            .eq(ChatHistory::getUserId, userId)
                            .eq(ChatHistory::getSessionId, sessionId)
                            .orderByAsc(ChatHistory::getCreateTime));

            for (ChatHistory h : chatHistory) {
                history.add(new LlmService.Message(h.getRole(), h.getContent()));
            }
        }

        response = llmService.chat(SYSTEM_PROMPT, message, history);
        saveHistory(userId, sessionId, message, response);
        return response;
    }

    private String processSpecialRequest(String message, String lowerMessage, Long userId) {
        if (CODE_PATTERN.matcher(lowerMessage).find()) {
            return generateCodeHelp(message);
        }

        if (IMAGE_PATTERN.matcher(lowerMessage).find()) {
            return generateImage(message);
        }

        if (DOCUMENT_PATTERN.matcher(lowerMessage).find()) {
            return processDocumentRequest(message);
        }

        if (QUIZ_PATTERN.matcher(lowerMessage).find()) {
            return getQuizRecommendations();
        }

        if (PROGRESS_PATTERN.matcher(lowerMessage).find()) {
            return getStudyProgress(userId);
        }

        if (KG_PATTERN.matcher(lowerMessage).find()) {
            return getKnowledgeGraphInfo(message);
        }

        if (containsGreeting(lowerMessage)) {
            return generateWelcomeMessage(userId);
        }

        if (containsGoodbye(lowerMessage)) {
            return "再见！祝你学习愉快！如果还有问题，随时可以再来找我。";
        }

        if (containsThankYou(lowerMessage)) {
            return "不客气！很高兴能帮到你。如果还有其他问题，随时问我。";
        }

        Matcher matcher = KNOWLEDGE_PATTERN.matcher(message);
        if (matcher.find()) {
            String topic = matcher.group(2).trim();
            return getKnowledgeDefinition(topic);
        }

        return null;
    }

    private String generateCodeHelp(String message) {
        if (message.contains("线性回归") || message.contains("linear regression")) {
            return generateLinearRegressionCode();
        }
        if (message.contains("神经网络") || message.contains("neural network")) {
            return generateNeuralNetworkCode();
        }
        if (message.contains("逻辑回归") || message.contains("logistic regression")) {
            return generateLogisticRegressionCode();
        }
        if (message.contains("K-means") || message.contains("聚类")) {
            return generateKMeansCode();
        }
        if (message.contains("决策树") || message.contains("decision tree")) {
            return generateDecisionTreeCode();
        }
        if (message.contains("随机森林") || message.contains("random forest")) {
            return generateRandomForestCode();
        }
        if (message.contains("梯度下降") || message.contains("gradient descent")) {
            return generateGradientDescentCode();
        }
        
        return generateCodeGuide();
    }

    private String generateLinearRegressionCode() {
        return """
            这是一个使用Python和scikit-learn实现线性回归的完整示例：

            ```python
            import numpy as np
            from sklearn.linear_model import LinearRegression
            from sklearn.model_selection import train_test_split
            from sklearn.metrics import mean_squared_error

            # 生成模拟数据
            np.random.seed(42)
            X = np.random.rand(100, 1) * 10  # 特征
            y = 2 * X + 3 + np.random.randn(100, 1) * 0.5  # 目标值

            # 划分训练集和测试集
            X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2)

            # 创建并训练模型
            model = LinearRegression()
            model.fit(X_train, y_train)

            # 输出模型参数
            print(f"斜率: {model.coef_[0][0]:.2f}")
            print(f"截距: {model.intercept_[0]:.2f}")

            # 预测
            y_pred = model.predict(X_test)

            # 评估模型
            mse = mean_squared_error(y_test, y_pred)
            print(f"均方误差: {mse:.4f}")
            ```

            **线性回归原理**：找到一条最佳拟合直线，使得所有数据点到直线的距离平方和最小。
            """;
    }

    private String generateNeuralNetworkCode() {
        return """
            这是一个使用PyTorch构建简单神经网络的示例：

            ```python
            import torch
            import torch.nn as nn
            import torch.optim as optim
            import numpy as np

            # 定义神经网络模型
            class SimpleNN(nn.Module):
                def __init__(self, input_size, hidden_size, output_size):
                    super(SimpleNN, self).__init__()
                    self.fc1 = nn.Linear(input_size, hidden_size)  # 输入层到隐藏层
                    self.relu = nn.ReLU()                          # 激活函数
                    self.fc2 = nn.Linear(hidden_size, output_size) # 隐藏层到输出层

                def forward(self, x):
                    x = self.fc1(x)
                    x = self.relu(x)
                    x = self.fc2(x)
                    return x

            # 超参数设置
            input_size = 10
            hidden_size = 20
            output_size = 2
            learning_rate = 0.001
            epochs = 100

            # 创建模型、损失函数和优化器
            model = SimpleNN(input_size, hidden_size, output_size)
            criterion = nn.CrossEntropyLoss()
            optimizer = optim.Adam(model.parameters(), lr=learning_rate)

            # 训练循环
            for epoch in range(epochs):
                # 生成模拟数据
                X = torch.randn(32, input_size)
                y = torch.randint(0, output_size, (32,))

                # 前向传播
                outputs = model(X)
                loss = criterion(outputs, y)

                # 反向传播和优化
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()

                if (epoch + 1) % 20 == 0:
                    print(f'Epoch [{epoch+1}/{epochs}], Loss: {loss.item():.4f}')
            ```

            **神经网络工作原理**：通过多层神经元的连接和激活函数的非线性变换，学习数据中的复杂模式。
            """;
    }

    private String generateLogisticRegressionCode() {
        return """
            这是一个使用scikit-learn实现逻辑回归的示例：

            ```python
            import numpy as np
            from sklearn.linear_model import LogisticRegression
            from sklearn.model_selection import train_test_split
            from sklearn.metrics import accuracy_score

            # 生成模拟数据
            np.random.seed(42)
            X = np.random.randn(200, 2)
            y = (X[:, 0] + X[:, 1] > 0).astype(int)

            # 划分数据集
            X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2)

            # 创建并训练模型
            model = LogisticRegression()
            model.fit(X_train, y_train)

            # 预测
            y_pred = model.predict(X_test)

            # 评估
            accuracy = accuracy_score(y_test, y_pred)
            print(f"准确率: {accuracy:.2f}")
            ```

            **逻辑回归**：使用sigmoid函数将线性组合映射到0-1区间，用于二分类问题。
            """;
    }

    private String generateKMeansCode() {
        return """
            这是一个使用scikit-learn实现K-means聚类的示例：

            ```python
            import numpy as np
            from sklearn.cluster import KMeans
            import matplotlib.pyplot as plt

            # 生成模拟数据
            np.random.seed(42)
            X = np.vstack([
                np.random.randn(50, 2) + [2, 2],
                np.random.randn(50, 2) + [-2, -2],
                np.random.randn(50, 2) + [2, -2]
            ])

            # 创建并训练模型
            kmeans = KMeans(n_clusters=3, random_state=42)
            labels = kmeans.fit_predict(X)

            # 可视化结果
            plt.scatter(X[:, 0], X[:, 1], c=labels, cmap='viridis')
            plt.scatter(kmeans.cluster_centers_[:, 0], 
                        kmeans.cluster_centers_[:, 1], 
                        marker='X', s=200, linewidths=3, color='red')
            plt.title('K-means Clustering')
            plt.show()
            ```

            **K-means原理**：将数据划分为K个簇，使得每个簇内的数据点到簇中心的距离最小。
            """;
    }

    private String generateDecisionTreeCode() {
        return """
            这是一个使用scikit-learn实现决策树的示例：

            ```python
            from sklearn.datasets import load_iris
            from sklearn.tree import DecisionTreeClassifier
            from sklearn.model_selection import train_test_split
            from sklearn.metrics import accuracy_score

            # 加载数据集
            iris = load_iris()
            X, y = iris.data, iris.target

            # 划分数据集
            X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2)

            # 创建并训练模型
            clf = DecisionTreeClassifier(max_depth=3)
            clf.fit(X_train, y_train)

            # 预测和评估
            y_pred = clf.predict(X_test)
            accuracy = accuracy_score(y_test, y_pred)
            print(f"准确率: {accuracy:.2f}")
            ```

            **决策树**：通过递归划分特征空间进行分类或回归，易于理解和解释。
            """;
    }

    private String generateRandomForestCode() {
        return """
            这是一个使用scikit-learn实现随机森林的示例：

            ```python
            from sklearn.datasets import load_wine
            from sklearn.ensemble import RandomForestClassifier
            from sklearn.model_selection import train_test_split
            from sklearn.metrics import classification_report

            # 加载数据集
            wine = load_wine()
            X, y = wine.data, wine.target

            # 划分数据集
            X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2)

            # 创建并训练模型
            rf = RandomForestClassifier(n_estimators=100, random_state=42)
            rf.fit(X_train, y_train)

            # 预测和评估
            y_pred = rf.predict(X_test)
            print(classification_report(y_test, y_pred))

            # 特征重要性
            importances = rf.feature_importances_
            print("特征重要性:", importances)
            ```

            **随机森林**：集成多个决策树，通过投票机制提高预测准确性和稳定性。
            """;
    }

    private String generateGradientDescentCode() {
        return """
            这是一个手动实现梯度下降的示例：

            ```python
            import numpy as np

            def gradient_descent(X, y, learning_rate=0.01, epochs=1000):
                n_samples, n_features = X.shape
                theta = np.zeros(n_features)  # 初始化参数
                
                for _ in range(epochs):
                    # 计算预测值
                    predictions = X.dot(theta)
                    
                    # 计算误差
                    error = predictions - y
                    
                    # 计算梯度
                    gradient = (2 / n_samples) * X.T.dot(error)
                    
                    # 更新参数
                    theta -= learning_rate * gradient
                
                return theta

            # 使用示例
            np.random.seed(42)
            X = np.random.rand(100, 1) * 10
            X = np.c_[np.ones(len(X)), X]  # 添加偏置项
            y = 2 * X[:, 1] + 3 + np.random.randn(100) * 0.5

            theta = gradient_descent(X, y)
            print(f"截距: {theta[0]:.2f}, 斜率: {theta[1]:.2f}")
            ```

            **梯度下降**：沿着损失函数的负梯度方向更新参数，最小化损失。
            """;
    }

    private String generateCodeGuide() {
        return """
            我可以帮你生成各种机器学习相关的代码示例。请告诉我你想要哪种代码：

            **常用算法代码：**
            - 线性回归 (Linear Regression)
            - 逻辑回归 (Logistic Regression)
            - 决策树 (Decision Tree)
            - 随机森林 (Random Forest)
            - K近邻 (KNN)
            - K均值聚类 (K-means)
            - 支持向量机 (SVM)
            - 神经网络 (Neural Network)

            **深度学习框架：**
            - PyTorch 入门示例
            - TensorFlow 入门示例

            **数据处理：**
            - NumPy 基础操作
            - Pandas 数据处理
            - Matplotlib 数据可视化

            请告诉我你需要哪一个，我会为你提供详细的代码示例和解释！
            """;
    }

    private String generateImage(String message) {
        String prompt = extractImagePrompt(message);
        
        if (prompt.isEmpty()) {
            return """
                请提供具体的图像描述，我可以帮你生成图片。例如：
                - 生成一张人工智能机器人的图片
                - 画一个神经网络示意图
                - 生成一张数据分析图表的图片
                - 画一只可爱的猫咪
                
                支持的风格：写实、动漫、插画、油画、素描、水彩、3D、像素风、赛博朋克、复古
                """;
        }

        try {
            String imageUrl = imageGenerationService.generateImage(prompt, 512, 512);
            
            if (imageUrl != null && !imageUrl.isEmpty()) {
                return String.format("好的！我已为你生成了图片：\n\n![生成的图片](%s)\n\n**提示词**：%s", imageUrl, prompt);
            } else {
                return String.format("正在为你生成图片...\n\n**提示词**：%s\n\n抱歉，当前图片生成服务暂时不可用。你可以通过以下方式获取图片：\n\n1. **图片素材网站**：访问图片素材网站搜索相关图片\n2. **AI绘图平台**：尝试使用其他AI绘图工具\n\n给你一个替代方案，以下是一些相关的免费图片资源：\n\n![示例图片](https://picsum.photos/512/512?random=%d)", prompt, System.currentTimeMillis() % 1000);
            }
        } catch (Exception e) {
            return String.format("图片生成服务暂时不可用。\n\n**提示词**：%s\n\n错误信息：%s", prompt, e.getMessage());
        }
    }

    private String extractImagePrompt(String message) {
        String[] keywords = {"生成图片", "画一张", "画一个", "图像", "图片", "生成图", "绘图"};
        
        String prompt = message;
        for (String keyword : keywords) {
            prompt = prompt.replace(keyword, "").trim();
        }
        
        return prompt;
    }

    private String getQuizRecommendations() {
        List<QuestionBank> questions = questionBankService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QuestionBank>()
                        .orderByDesc(QuestionBank::getDifficulty)
                        .last("LIMIT 5"));

        if (questions.isEmpty()) {
            return "暂时没有推荐的题目。请先学习一些基础知识，然后再进行练习。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("这里有一些推荐的练习题：\n\n");
        
        for (int i = 0; i < questions.size(); i++) {
            QuestionBank q = questions.get(i);
            String difficulty = q.getDifficulty() == 1 ? "简单" : q.getDifficulty() == 2 ? "中等" : "困难";
            sb.append(String.format("%d. %s\n   难度：%s\n   类型：%s\n\n", 
                    i + 1, q.getContent(), difficulty, q.getQuestionType()));
        }

        sb.append("你可以访问测试页面进行练习，完成练习后可以获得积分奖励！");
        return sb.toString();
    }

    private String getStudyProgress(Long userId) {
        if (userId == null) {
            return "请先登录，我才能帮你查看学习进度。登录后可以查看：\n- 已学习的知识点\n- 学习时间统计";
        }

        long completedCount = studyProgressService.count(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudyProgress>()
                        .eq(StudyProgress::getUserId, userId)
                        .eq(StudyProgress::getStatus, 1));

        StudyProgress latestProgress = studyProgressService.getOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudyProgress>()
                        .eq(StudyProgress::getUserId, userId)
                        .orderByDesc(StudyProgress::getUpdateTime)
                        .last("LIMIT 1"));

        if (latestProgress == null) {
            return "你还没有学习记录。开始学习人工智能基础知识吧！";
        }

        return String.format("你的学习进度：\n\n" +
                "已完成知识点：%d 个\n" +
                "最近学习时间：%s\n\n" +
                "继续加油！建议按照知识图谱的顺序进行学习。",
                completedCount,
                latestProgress.getLastVisitTime() != null ? latestProgress.getLastVisitTime().toLocalDate().toString() : "暂无");
    }

    private String getKnowledgeGraphInfo(String message) {
        List<KgKnowledgePoint> points = kgKnowledgePointService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KgKnowledgePoint>()
                        .last("LIMIT 6"));

        if (points.isEmpty()) {
            return "知识图谱正在建设中，请稍后再试。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("知识图谱包含以下主要知识点：\n\n");
        
        for (KgKnowledgePoint point : points) {
            sb.append(String.format("• %s\n  - %s\n\n", point.getName(), point.getDescription()));
        }

        sb.append("你可以访问知识图谱页面查看完整的知识结构和学习路径！");
        return sb.toString();
    }

    private String getKnowledgeDefinition(String topic) {
        List<KgKnowledgePoint> points = kgKnowledgePointService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KgKnowledgePoint>()
                        .like(KgKnowledgePoint::getName, topic)
                        .last("LIMIT 3"));

        if (!points.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("找到以下相关知识点：\n\n");
            for (KgKnowledgePoint point : points) {
                sb.append(String.format("【%s】\n%s\n\n", point.getName(), point.getDescription()));
            }
            return sb.toString();
        }

        return null;
    }

    private String generateWelcomeMessage(Long userId) {
        String baseMessage = """
            你好！我是AI课程助教，很高兴为你服务！

            我可以帮助你：

            📚 **知识解答**
            - 解释人工智能基础概念
            - 讲解机器学习算法原理
            - 说明深度学习模型架构

            💻 **代码帮助**
            - 提供Python代码示例
            - 解释代码逻辑
            - 帮助调试代码

            📊 **学习辅助**
            - 推荐练习题
            - 查看学习进度
            - 提供学习建议

            🗺️ **知识图谱**
            - 了解知识点关联
            - 规划学习路径

            请问你想了解哪方面的内容？
            """;

        if (userId != null) {
            long completedCount = studyProgressService.count(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudyProgress>()
                            .eq(StudyProgress::getUserId, userId)
                            .eq(StudyProgress::getStatus, 1));
            if (completedCount > 0) {
                baseMessage += String.format("\n\n🎉 你已经学习了 %d 个知识点，继续加油！", completedCount);
            }
        }

        return baseMessage;
    }

    private boolean containsGreeting(String message) {
        String[] greetings = {"你好", "hello", "hi", "您好", "早上好", "下午好", "晚上好", "嗨"};
        for (String greeting : greetings) {
            if (message.contains(greeting)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsGoodbye(String message) {
        String[] goodbyes = {"再见", "拜拜", "bye", "byebye", "下次见"};
        for (String goodbye : goodbyes) {
            if (message.contains(goodbye)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsThankYou(String message) {
        String[] thanks = {"谢谢", "谢谢你", "thank you", "感谢", "非常感谢"};
        for (String thank : thanks) {
            if (message.contains(thank)) {
                return true;
            }
        }
        return false;
    }

    private String processDocumentRequest(String message) {
        String lowerMessage = message.toLowerCase();
        
        if (lowerMessage.contains("总结") || lowerMessage.contains("摘要")) {
            String content = extractDocumentContent(message);
            if (content.isEmpty()) {
                return "请提供需要总结的文档内容，我可以帮你：\n\n📝 **文档总结**\n- 概括主要内容\n- 提取关键要点\n- 生成简洁摘要\n\n请输入文档内容并说明需要总结。";
            }
            return documentService.summarize(content);
        }
        
        if (lowerMessage.contains("翻译")) {
            String content = extractDocumentContent(message);
            String targetLang = "中文";
            if (lowerMessage.contains("英文")) {
                targetLang = "英文";
            } else if (lowerMessage.contains("日语")) {
                targetLang = "日语";
            } else if (lowerMessage.contains("韩语")) {
                targetLang = "韩语";
            }
            if (content.isEmpty()) {
                return "请提供需要翻译的内容，我可以帮你翻译成多种语言：\n\n🌍 **翻译服务**\n- 中文 ↔ 英文\n- 中文 ↔ 日语\n- 中文 ↔ 韩语\n\n示例：翻译 你好世界 成英文";
            }
            return documentService.translate(content, targetLang);
        }
        
        if (lowerMessage.contains("提取要点") || lowerMessage.contains("关键点")) {
            String content = extractDocumentContent(message);
            if (content.isEmpty()) {
                return "请提供需要提取要点的文档内容，我可以帮你：\n\n🔑 **要点提取**\n- 提取主要观点\n- 列出关键数据\n- 识别核心概念\n\n请输入文档内容并说明需要提取要点。";
            }
            return documentService.extractKeyPoints(content);
        }
        
        if (lowerMessage.contains("出题") || lowerMessage.contains("生成题目")) {
            String content = extractDocumentContent(message);
            if (content.isEmpty()) {
                return "请提供文档内容，我可以根据内容生成测试题目：\n\n📋 **出题服务**\n- 选择题\n- 判断题\n- 涵盖主要知识点\n\n请输入文档内容并说明需要生成题目。";
            }
            return documentService.generateQuestions(content);
        }
        
        return "我可以帮你处理文档相关任务：\n\n📄 **文档助手功能**\n\n1. **文档总结** - 概括主要内容，提取关键要点\n2. **翻译服务** - 支持中英日韩等语言互译\n3. **要点提取** - 从文档中提取关键信息\n4. **出题服务** - 根据文档生成测试题目\n\n请告诉我你需要处理的文档内容和具体需求！";
    }

    private String extractDocumentContent(String message) {
        String[] keywords = {"总结", "摘要", "翻译", "提取要点", "关键点", "出题", "生成题目"};
        
        String content = message;
        for (String keyword : keywords) {
            content = content.replace(keyword, "").trim();
        }
        
        return content;
    }

    private void saveHistory(Long userId, String sessionId, String message, String response) {
        if (userId == null) return;

        ChatHistory userMessage = new ChatHistory();
        userMessage.setUserId(userId);
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(message);
        chatHistoryService.save(userMessage);

        ChatHistory assistantMessage = new ChatHistory();
        assistantMessage.setUserId(userId);
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(response);
        chatHistoryService.save(assistantMessage);
    }
}