SET NAMES utf8mb4;

-- 1. k-means算法
UPDATE kg_knowledge_point SET resource_type='document', introduction=_utf8mb4 '## 什么是K-means聚类

K-means是最常用的无监督学习聚类算法之一，通过迭代将数据划分为K个簇。

### 算法步骤

1. **初始化**：随机选择K个中心点（质心）
2. **分配**：将每个数据点分配到最近的质心
3. **更新**：重新计算每个簇的质心
4. **迭代**：重复直到收敛

### 目标函数

最小化簇内平方误差：
$$J = \sum_{j=1}^{K} \sum_{i \in C_j} ||x^{(i)} - \mu_j||^2$$

### 选择K值

1. **肘部法则(Elbow Method)**：观察拐点
2. **轮廓系数(Silhouette Score)**：衡量聚类质量', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

1. **概念理解**：先理解聚类的基本思想
2. **代码实现**：推荐使用sklearn库实现
3. **实践应用**：在真实数据集上练习

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=1;

-- 2. 人工智能的定义
UPDATE kg_knowledge_point SET resource_type='course', introduction=_utf8mb4 '## 什么是人工智能

人工智能（Artificial Intelligence）是研究开发用于模拟、延伸和扩展人的智能的理论、方法、技术及应用系统的一门新的技术科学。

### 强弱人工智能

- **弱人工智能**：专注于特定任务，如语音助手、图像识别
- **强人工智能**：具有通用智能，能像人类一样思考和推理（目前仍是研究目标）

### 核心目标

1. 知识推理：模拟人类的逻辑推理能力
2. 自动学习：从数据中自动获取知识
3. 智能交互：自然地与人类进行交流

### 技术分支

机器学习、计算机视觉、自然语言处理、机器人学等', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

1. **适合人群**：零基础学习者，对AI感兴趣的任何人
2. **学习路线**：建议先通过视频课程了解AI整体轮廓

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=2;

-- 3. 人工智能的发展历程
UPDATE kg_knowledge_point SET resource_type='document', introduction=_utf8mb4 '## 人工智能发展历程

### 萌芽期（1940-1956）

- 1943年：McCulloch和Pitts提出神经元模型
- 1950年：图灵发表《计算机器与智能》
- 1956年：达特茅斯会议，AI正式诞生

### 三次浪潮

- **第一次(1956-1974)**：符号主义盛行
- **第二次(1980-1987)**：专家系统兴起
- **第三次(1993-至今)**：深度学习突破性进展', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

这部分内容适合作为历史背景了解，不需要深入研究细节。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=3;

-- 4. 人工智能的研究领域
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 人工智能研究领域

### 主要研究方向

1. **机器学习**：从数据中自动学习
2. **深度学习**：多层神经网络特征学习
3. **计算机视觉**：让机器看懂图像和视频
4. **自然语言处理**：理解和生成人类语言
5. **语音识别**：将语音转换为文本
6. **机器人学**：设计和控制智能机器人
7. **知识图谱**：结构化表示实体关系
8. **推荐系统**：个性化内容推荐', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

了解各个研究领域的基本概念，后续可以选择感兴趣的方向深入学习。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=4;

-- 5. 人工智能的应用场景
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## AI应用场景

### 医疗健康

- 医学影像诊断（X光、CT、MRI分析）
- 药物研发：加速新药发现
- 辅助诊断：症状分析和疾病预测

### 金融服务

- 风控模型：信用评估、反欺诈
- 智能投顾：个性化投资建议
- 算法交易：高频交易策略

### 交通出行

- 自动驾驶：L4/L5级无人驾驶
- 智能交通：信号优化、拥堵预测

### 其他领域

教育、制造业、娱乐媒体、安全监控等', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

这部分内容适合作为了解性学习，实际应用中需要结合具体领域深入研究。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=5;

-- 6. 人工智能的伦理与挑战
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## AI伦理与挑战

### 伦理问题

1. **隐私保护**：数据收集和使用边界
2. **算法偏见**：公平性和歧视问题
3. **责任归属**：AI决策失误的责任认定
4. **就业影响**：自动化对就业的冲击

### 技术挑战

1. **可解释性**：深度学习的黑盒问题
2. **安全性**：对抗样本攻击
3. **数据依赖**：高质量数据需求

### 社会影响

- 数字鸿沟：AI发展不均衡
- 信息茧房：算法推荐同质化
- 深度伪造：虚假信息泛滥', evaluation=_utf8mb4 '### 学习难度

**难度**：入门级

### 学习建议

这部分内容适合作为补充知识了解，AI伦理日益重要，建议关注。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=6;

-- 8. 监督学习详解
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 监督学习详解

### 概念

使用已标注的训练数据学习输入到输出的映射关系。

### 分类问题

预测离散标签
- 二分类：是/否、垃圾邮件/正常邮件
- 多分类：图片分类、疾病诊断

### 回归问题

预测连续值
- 房价预测、股票价格、温度预测

### 常用算法

| 算法 | 类型 | 适用场景 |
|------|------|----------|
| 线性回归 | 回归 | 连续值预测 |
| 逻辑回归 | 分类 | 二分类问题 |
| 决策树 | 分类/回归 | 规则可解释性 |
| SVM | 分类 | 高维数据 |', evaluation=_utf8mb4 '### 学习难度

**难度**：基础

### 学习建议

1. **算法选择**：根据问题类型选择合适算法
2. **评估指标**：分类用准确率、精确率、召回率；回归用MSE、R²

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=8;

-- 9. 无监督学习详解
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 无监督学习详解

### 概念

从未标注的数据中发现模式和结构。

### 主要任务

1. **聚类**：将相似样本分到同一簇
   - K-means、层次聚类、DBSCAN

2. **降维**：减少特征数量同时保留信息
   - PCA、t-SNE、UMAP

3. **异常检测**：识别异常数据点

4. **关联规则**：发现数据项之间的关系', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

1. **聚类入门**：K-means是最简单实用的聚类算法
2. **降维必学**：PCA是基础，必须掌握

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=9;

-- 10. 模型评估指标
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 模型评估指标

### 分类指标

#### 准确率 (Accuracy)
正确预测的比例

#### 精确率 (Precision)
预测为正例中实际为正例的比例

#### 召回率 (Recall)
实际正例中被正确预测的比例

#### F1分数
精确率和召回率的调和平均

### 回归指标

- **MSE**：均方误差
- **MAE**：平均绝对误差
- **R²**：决定系数', evaluation=_utf8mb4 '### 学习难度

**难度**：基础

### 学习建议

这些评估指标是模型评估的基础，必须掌握。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=10;

-- 11. 过拟合与欠拟合
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 过拟合与欠拟合

### 欠拟合 (Underfitting)

模型过于简单，无法捕捉数据中的模式

**表现**：训练集和测试集性能都差

**解决方法**：
1. 增加模型复杂度
2. 增加特征
3. 减少正则化

### 过拟合 (Overfitting)

模型过于复杂，记住了训练数据的噪声

**表现**：训练集性能好，测试集性能差

**解决方法**：
1. 增加训练数据
2. 减少模型复杂度
3. 正则化(L1/L2)
4. Dropout
5. 早停

### 偏差-方差权衡

总误差 = 偏差² + 方差 + 不可约误差', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

理解过拟合和欠拟合的概念对于模型调优非常重要。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=11;

-- 12. 特征工程
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 特征工程

### 数据预处理

1. **缺失值处理**
   - 删除、均值填充、预测模型填充

2. **异常值处理**
   - 统计方法（3σ原则）、IQR方法

3. **数据标准化**
   - Min-Max归一化
   - Z-score标准化

### 特征变换

1. 对数变换：处理偏态分布
2. Box-Cox变换：正态化
3. 分桶(Binning)：离散化连续变量

### 特征选择

1. 过滤法：相关系数、卡方检验
2. 包装法：递归特征消除
3. 嵌入法：L1正则化、树模型特征重要性', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

特征工程是机器学习中非常重要的一环，直接影响模型性能。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=12;

-- 13. 神经网络基础
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 神经网络基础

### 神经元模型

- 输入：x₁, x₂, ..., xₙ
- 权重：w₁, w₂, ..., wₙ
- 偏置：b
- 激活函数：σ
- 输出：y = σ(Σwᵢxᵢ + b)

### 常用激活函数

| 函数 | 公式 | 特点 |
|------|------|------|
| Sigmoid | 1/(1+e⁻ˣ) | 输出0-1，易饱和 |
| Tanh | (eˣ-e⁻ˣ)/(eˣ+e⁻ˣ) | 输出-1到1 |
| ReLU | max(0,x) | 计算快，梯度消失少 |

### 网络结构

1. 输入层：接收特征
2. 隐藏层：特征提取
3. 输出层：预测结果', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

理解神经网络的基本原理是学习深度学习的基础。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=13;

-- 16. 循环神经网络RNN
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 循环神经网络(RNN)

### 基本结构

- 时间步(timestep)：T
- 隐藏状态：h
- 输入：x
- 输出：o

### 前向计算

$$h_t = f(W \cdot h_{t-1} + U \cdot x_t + b)$$

### 问题

1. **梯度消失**：长序列依赖问题
2. **梯度爆炸**：训练不稳定

### 改进变体

| 变体 | 改进 |
|------|------|
| LSTM | 门控机制，长期依赖 |
| GRU | 简化门控，训练更快 |', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

1. **基础概念**：理解序列数据处理的基本思想
2. **LSTM/GRU**：标准RNN有梯度消失问题，LSTM和GRU是改进版本

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=16;

-- 18. 优化算法
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 优化算法

### 梯度下降变体

- **BGD**：使用全部数据，收敛稳定但慢
- **SGD**：使用单个样本，收敛快但震荡
- **Mini-Batch GD**：使用一批数据，平衡效率和稳定性

### 高级优化器

| 算法 | 特点 |
|------|------|
| SGD | 简单有效 |
| Momentum | 加速收敛 |
| AdaGrad | 自适应学习率 |
| RMSProp | 处理非平稳问题 |
| Adam | 默认最优 |

### 学习率策略

1. 固定学习率
2. 学习率衰减
3. Warmup
4. 余弦退火', evaluation=_utf8mb4 '### 学习难度

**难度**：基础到进阶

### 学习建议

1. **入门**：从SGD开始
2. **工程实践**：大多数情况下Adam效果很好

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=18;

-- 19. 生成对抗网络GAN
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 生成对抗网络(GAN)

### 基本原理

GAN由两个网络组成：
- **生成器(Generator)**：生成假样本
- **判别器(Discriminator)**：区分真假样本

### 对抗训练

$$\min_G \max_D E[log D(x)] + E[log(1-D(G(z)))]$$

### 经典GAN变体

| 模型 | 创新 |
|------|------|
| DCGAN | 深度卷积GAN |
| WGAN | Wasserstein距离 |
| StyleGAN | 风格控制 |
| CycleGAN | 域迁移 |', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

GAN是生成模型的核心，理解其原理对于生成式AI学习很重要。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=19;

-- 21. 词向量表示
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 词向量表示

### 为什么需要词向量

计算机无法直接处理文本，需要将文本转换为数值向量。

### 发展历程

1. **离散表示**：One-Hot编码
2. **分布式表示**：词嵌入(Word Embedding)
3. **上下文表示**：预训练模型

### Word2Vec

Google 2013年提出的词向量模型
- Skip-gram：从中心词预测上下文
- CBOW：从上下文预测中心词

### 预训练语言模型

BERT、GPT等', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

1. **Word2Vec**：理解CBOW和Skip-gram两种模型
2. **预训练模型**：BERT是必须掌握的概念

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=21;

-- 23. 序列到序列模型
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 序列到序列(Seq2Seq)模型

### 任务定义

输入一个序列，输出另一个序列

### 应用场景

- 机器翻译：你好 → Hello
- 文本摘要：长文 → 短文
- 对话系统：问 → 答

### 基本架构

```
Encoder → Context → Decoder
```

### 注意力机制

- 让Decoder关注输入的相关部分
- 解决长序列信息丢失问题', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

Seq2Seq是NLP中非常重要的模型架构，是Transformer的基础。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=23;

-- 25. 知识图谱构建
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 知识图谱构建

### 构建流程

数据收集 → 知识抽取 → 知识融合 → 知识存储 → 应用服务

### 1. 知识抽取

- **实体抽取(NER)**：序列标注方法、BERT-CRF
- **关系抽取**：监督学习、远程监督方法

### 2. 知识融合

- **实体对齐**：相似度计算
- **冲突检测**：投票策略

### 3. 知识存储

- RDF图数据库：Apache Jena
- 属性图数据库：Neo4j', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

知识图谱构建涉及多个技术环节，需要有一定的NLP基础。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=25;

-- 26. 知识表示学习
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 知识表示学习

### 什么是知识表示学习

将知识图谱中的实体和关系映射到低维稠密向量空间。

### 经典模型

#### TransE

核心思想：h + r ≈ t

适用一对一关系

#### TransH

让实体在不同关系下有不同表示

#### TransR

实体和关系在不同空间

### 评估任务

- 链接预测
- 三元组分类', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

知识表示学习是知识图谱领域的核心研究方向。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=26;

-- 28. 算法偏见与公平
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 算法偏见与公平

### 什么是算法偏见

AI系统在决策中对某些群体产生系统性不公平。

### 偏见来源

1. **数据偏见**：训练数据不平衡、历史偏见延续
2. **算法偏见**：特征选择偏差、优化目标偏差

### 公平性定义

- **人口统计学公平**：对不同群体应有相同预测率
- **均等机会**：对相同条件的个体应有相同预测

### 解决方案

- 数据层面：数据平衡和增强
- 算法层面：公平性约束优化', evaluation=_utf8mb4 '### 学习难度

**难度**：进阶

### 学习建议

AI公平性日益重要，建议了解相关概念和方法。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=28;

-- 29. AI安全与对抗攻击
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## AI安全与对抗攻击

### 对抗攻击类型

1. **对抗样本**：在输入中添加难以察觉的扰动，导致模型错误
2. **数据投毒**：在训练数据中植入恶意样本
3. **模型倒库**：从模型输出恢复训练数据

### 防御方法

1. **对抗训练**：在训练中加入对抗样本
2. **输入预处理**：特征压缩、随机化
3. **模型加固**：蒸馏防御、正则化', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

AI安全是当前研究热点，对于实际应用非常重要。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=29;

-- 31. 隐私保护与联邦学习
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 隐私保护与联邦学习

### 隐私威胁

1. **数据泄露**：训练数据包含敏感信息
2. **成员推断攻击**：判断样本是否在训练集中
3. **模型反演**：从模型恢复训练样本

### 隐私保护技术

1. **差分隐私**：在数据或计算中添加噪声
2. **联邦学习**：分布式训练，保护数据本地化
3. **安全多方计算**：多方协作计算，不暴露原始数据

### 联邦学习框架

TensorFlow Federated、PySyft、FATE', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

隐私保护是AI发展的重要方向，特别是在医疗、金融等领域。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=31;

-- 34. 马尔可夫决策过程
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 马尔可夫决策过程(MDP)

### 核心要素

- **状态集合 S**：所有可能的状态
- **动作集合 A**：所有可能的动作
- **转移概率 P**：状态转移的概率
- **奖励函数 R**：采取动作后的奖励
- **折扣因子 γ**：未来奖励的重要性

### 目标

最优化累计折扣奖励的期望

### 马尔可夫性质

未来只与当前状态有关，与过去无关', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

MDP是强化学习的数学基础，需要一定的数学基础。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=34;

-- 35. 深度Q网络DQN
UPDATE kg_knowledge_point SET introduction=_utf8mb4 '## 深度Q网络(DQN)

### 核心思想

将深度学习与Q-Learning结合，使用神经网络近似Q值函数。

### 关键技术

1. **经验回放**：存储经验到回放缓冲区，随机采样，打破数据相关性
2. **目标网络**：定期更新目标网络的参数，提高收敛性

### 应用

Atari游戏、机器人控制、自动驾驶', evaluation=_utf8mb4 '### 学习难度

**难度**：高级

### 学习建议

DQN是深度强化学习的入门模型，建议结合实践学习。

### 推荐资源

待添加', external_links=_utf8mb4 '[{"title":"待添加","url":"#","description":"暂无外部资源链接，待管理员添加","icon":"el-icon-warning","rating":0,"tag":"待添加","featured":false}]' WHERE id=35;
