UPDATE kg_knowledge_point SET content = '## 机器学习概述

### 定义
机器学习是对能通过经验自动改进的计算机算法的研究。

### 组成要素
1. **数据**：训练样本
2. **模型**：学习的假设空间
3. **算法**：优化方法
4. **评估指标**：衡量模型性能

### 工作流程
```
数据收集 → 数据预处理 → 特征工程 → 模型训练 → 模型评估 → 部署
```

### 重要概念
- **特征(Feature)**：输入变量
- **标签(Label)**：输出目标
- **训练集(Training Set)**：学习用的数据
- **测试集(Test Set)**：评估用的数据
- **泛化能力(Generalization)**：对新数据的适应能力
' WHERE name = '机器学习概述';

UPDATE kg_knowledge_point SET content = '## 监督学习

### 概念
监督学习使用已标注的训练数据学习输入到输出的映射关系。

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
| 随机森林 | 分类/回归 | 集成学习 |
| SVM | 分类 | 高维数据 |
| 神经网络 | 分类/回归 | 复杂模式 |
' WHERE name = '监督学习详解';

UPDATE kg_knowledge_point SET content = '## 无监督学习

### 概念
无监督学习从未标注的数据中发现模式和结构。

### 聚类(Clustering)
将相似样本分到同一簇
- K-means
- 层次聚类
- DBSCAN

### 降维(Dimensionality Reduction)
减少特征数量同时保留信息
- PCA
- t-SNE
- UMAP

### 异常检测(Anomaly Detection)
识别异常数据点
- Isolation Forest
- One-Class SVM

### 关联规则(Association Rule)
发现数据项之间的关系
- Apriori
- FP-Growth
' WHERE name = '无监督学习详解';

UPDATE kg_knowledge_point SET content = '## 模型评估指标

### 分类指标

#### 准确率 (Accuracy)
正确预测的比例
```
Accuracy = (TP + TN) / (TP + TN + FP + FN)
```

#### 精确率 (Precision)
预测为正例中实际为正例的比例
```
Precision = TP / (TP + FP)
```

#### 召回率 (Recall)
实际正例中被正确预测的比例
```
Recall = TP / (TP + FN)
```

#### F1分数
精确率和召回率的调和平均
```
F1 = 2 * (Precision * Recall) / (Precision + Recall)
```

### 回归指标

#### 均方误差 (MSE)
```
MSE = (1/n) * Σ(y_actual - y_pred)²
```

#### 平均绝对误差 (MAE)
```
MAE = (1/n) * Σ|y_actual - y_pred|
```

#### R² 决定系数
衡量模型对数据的拟合程度
' WHERE name = '模型评估指标';

UPDATE kg_knowledge_point SET content = '## 过拟合与欠拟合

### 欠拟合 (Underfitting)
模型过于简单，无法捕捉数据中的模式

**表现**：
- 训练集和测试集性能都差
- 高偏差(High Bias)

**解决方法**：
1. 增加模型复杂度
2. 增加特征
3. 减少正则化

### 过拟合 (Overfitting)
模型过于复杂，记住了训练数据的噪声

**表现**：
- 训练集性能好，测试集性能差
- 高方差(High Variance)

**解决方法**：
1. 增加训练数据
2. 减少模型复杂度
3. 正则化(L1/L2)
4. Dropout
5. 早停(Early Stopping)
6. 交叉验证

### 偏差-方差权衡 (Bias-Variance Tradeoff)
```
总误差 = 偏差² + 方差 + 不可约误差
```
' WHERE name = '过拟合与欠拟合';

UPDATE kg_knowledge_point SET content = '## 深度学习概述

### 什么是深度学习
深度学习是使用具有多个隐藏层的神经网络来学习数据的层次化表示。

### 发展历程
1. **1943年**：神经元模型诞生
2. **1986年**：反向传播算法
3. **2006年**：深度信念网络，深度学习正式提出
4. **2012年**：AlexNet在ImageNet竞赛突破
5. **2017年**：Transformer架构
6. **2020年至今**：大语言模型爆发

### 核心优势
1. **自动特征学习**：无需手工设计特征
2. **端到端学习**：直接从原始数据到输出
3. **通用性**：可应用于多种任务
4. **可扩展性**：数据越多性能越好

### 应用领域
- 计算机视觉（图像分类、目标检测）
- 自然语言处理（机器翻译、文本生成）
- 语音识别（语音助手、声纹识别）
' WHERE name = '深度学习概述';

UPDATE kg_knowledge_point SET content = '## 卷积神经网络(CNN)

### 基本结构
1. **卷积层(Convolutional Layer)**
   - 卷积核(Filter/Kernel)
   - 步长(Stride)
   - 填充(Padding)
   - 特征图(Feature Map)

2. **池化层(Pooling Layer)**
   - 最大池化(Max Pooling)
   - 平均池化(Average Pooling)

3. **全连接层(Fully Connected Layer)**
   - 分类器

### 经典网络

| 网络 | 年份 | 创新点 |
|------|------|--------|
| LeNet | 1998 | 早期CNN结构 |
| AlexNet | 2012 | Dropout、ReLU |
| VGG | 2014 | 小卷积核堆叠 |
| ResNet | 2015 | 残差连接 |
| EfficientNet | 2019 | 复合缩放 |
' WHERE name = '卷积神经网络CNN';

UPDATE kg_knowledge_point SET content = '## 循环神经网络(RNN)

### 基本结构
- 时间步(timestep)：T
- 隐藏状态：h
- 输入：x
- 输出：o

### 前向计算
```
h = f(W·h + U·x + b)
o = g(V·h + c)
```

### 问题
1. **梯度消失**：长序列依赖问题
2. **梯度爆炸**：训练不稳定

### 改进变体

| 变体 | 改进 |
|------|------|
| LSTM | 门控机制，长期依赖 |
| GRU | 简化门控，训练更快 |
| Bi-RNN | 双向信息 |

### 应用场景
- 机器翻译
- 文本生成
- 语音识别
- 时间序列预测
' WHERE name = '循环神经网络RNN';

UPDATE kg_knowledge_point SET content = '## Transformer架构

### 核心组件

#### 1. 自注意力机制(Self-Attention)
```
Attention(Q, K, V) = softmax(QK / √d) × V
```
- Q(Query)：查询向量
- K(Key)：键向量
- V(Value)：值向量

#### 2. 多头注意力(Multi-Head Attention)
并行计算多个注意力

#### 3. 位置编码(Positional Encoding)
- 正弦/余弦编码
- 可学习的位置嵌入

#### 4. 前馈网络(FFN)
```
FFN(x) = max(0, xW₁ + b₁)W₂ + b₂
```

### 经典模型
1. **BERT**：双向编码器，掩码语言模型
2. **GPT**：单向解码器，自回归生成
3. **T5**：Encoder-Decoder架构
4. **ViT**：Vision Transformer
' WHERE name = 'Transformer架构';
