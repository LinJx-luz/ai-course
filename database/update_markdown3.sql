UPDATE kg_knowledge_point SET content = '## 优化算法

### 梯度下降变体

#### 批量梯度下降(BGD)
- 使用全部数据
- 收敛稳定，但慢

#### 随机梯度下降(SGD)
- 使用单个样本
- 收敛快，但震荡

#### 小批量梯度下降(Mini-Batch GD)
- 使用一批数据
- 平衡效率和稳定性

### 高级优化器

| 算法 | 更新规则 | 特点 |
|------|----------|------|
| SGD | θ = θ - η∇L | 简单有效 |
| Momentum | v = γv + η∇L | 加速收敛 |
| AdaGrad | θ = θ - η/√(G+ε)∇L | 自适应学习率 |
| RMSProp | 使用指数衰减 | 处理非平稳问题 |
| Adam | Momentum + RMSProp | 默认最优 |

### 学习率策略
1. **固定学习率**
2. **学习率衰减**
3. **Warmup**
4. **余弦退火**
' WHERE name = '优化算法';

UPDATE kg_knowledge_point SET content = '## 生成对抗网络(GAN)

### 基本原理
GAN由两个网络组成：
- **生成器(Generator)**：生成假样本
- **判别器(Discriminator)**：区分真假样本

### 对抗训练
```
min_G max_D E[log D(x)] + E[log(1-D(G(z)))]
```

### 训练过程
1. 固定生成器，训练判别器
2. 固定判别器，训练生成器
3. 交替迭代

### 经典GAN变体

| 模型 | 创新 |
|------|------|
| DCGAN | 深度卷积GAN |
| WGAN | Wasserstein距离 |
| CGAN | 条件生成 |
| StyleGAN | 风格控制 |
| CycleGAN | 域迁移 |

### 应用
- 图像生成
- 图像翻译
- 超分辨率
- 图像编辑
- 数据增强
' WHERE name = '生成对抗网络GAN';

UPDATE kg_knowledge_point SET content = '## 自然语言处理概述

### 什么是NLP
自然语言处理是计算机科学和人工智能的交叉领域，研究如何实现人机自然语言交互。

### NLP任务分类

#### 基础任务
- 分词(Word Segmentation)
- 词性标注(POS Tagging)
- 命名实体识别(NER)
- 依存句法分析

#### 高层任务
- 文本分类
- 情感分析
- 机器翻译
- 问答系统
- 文本摘要
- 对话系统

### 技术框架
```
文本 → 分词 → 词性标注 → 命名实体识别 → 句法分析 → 语义分析 → 任务输出
```
' WHERE name = 'NLP概述';

UPDATE kg_knowledge_point SET content = '## 词向量表示

### 为什么需要词向量
计算机无法直接处理文本，需要将文本转换为数值向量。

### 发展历程
1. **离散表示**：One-Hot编码
2. **分布式表示**：词嵌入(Word Embedding)
3. **上下文表示**：预训练模型

### One-Hot编码
- 词表大小为V
- 每个词表示为V维向量
- 只有对应位置为1，其他为0

**问题**：维度灾难、语义鸿沟

### Word2Vec
Google 2013年提出的词向量模型

#### Skip-gram
从中心词预测上下文

#### CBOW
从上下文预测中心词

### 预训练语言模型

| 模型 | 特点 |
|------|------|
| ELMo | 双向LSTM |
| BERT | 双向上下文掩码 |
| GPT | 单向自回归 |
| RoBERTa | 优化BERT |
' WHERE name = '词向量表示';

UPDATE kg_knowledge_point SET content = '## 文本分类

### 任务定义
给定文本，预测其所属类别

### 应用场景
- 垃圾邮件检测
- 情感分析
- 新闻分类
- 意图识别

### 传统方法
1. **TF-IDF + 分类器**
   - SVM
   - 朴素贝叶斯
   - 逻辑回归

2. **特征工程**
   - 词袋模型(BOW)
   - N-gram特征
   - 词性特征

### 深度学习方法

#### CNN for Text
```
Embedding → Conv → Pooling → FC → Output
```

#### RNN for Text
```
Embedding → LSTM/GRU → FC → Output
```

#### Attention
```
Embedding → Self-Attention → FC → Output
```
' WHERE name = '文本分类';

UPDATE kg_knowledge_point SET content = '## 序列到序列(Seq2Seq)模型

### 任务定义
输入一个序列，输出另一个序列

### 应用场景
- 机器翻译：你好 → Hello
- 文本摘要：长文 → 短文
- 对话系统：问 → 答
- 语音识别：语音 → 文本

### 基本架构
```
Encoder → Context → Decoder
```

### Encoder
处理输入序列，生成上下文向量
- RNN/LSTM/GRU
- Transformer Encoder

### Decoder
基于上下文向量生成输出序列
- RNN/LSTM/GRU
- Transformer Decoder

### 注意力机制
- 让Decoder关注输入的相关部分
- 解决长序列信息丢失问题
' WHERE name = '序列到序列模型';

UPDATE kg_knowledge_point SET content = '## 知识图谱概述

### 什么是知识图谱
知识图谱是用图结构表示知识的语义网络，由节点（实体）和边（关系）组成。

### 核心元素
1. **实体(Entity)**
   - 现实世界的事物
   - 如：人、地点、组织、概念

2. **关系(Relation)**
   - 实体之间的联系
   - 如：位于、属于、配偶

3. **属性(Attribute)**
   - 实体的特征
   - 如：姓名、年龄、颜色

4. **三元组(Triple)**
   - 知识的基本单元
   - (头实体, 关系, 尾实体)

### 表示示例
```
(张三, 居住于, 北京)
(北京, 位于, 中国)
(张三, 配偶, 李四)
```
' WHERE name = '知识图谱概述';

UPDATE kg_knowledge_point SET content = '## 知识图谱构建

### 构建流程
```
数据收集 → 知识抽取 → 知识融合 → 知识存储 → 应用服务
```

### 1. 知识抽取
从不同来源抽取知识

#### 实体抽取(NER)
- 序列标注方法
- BERT-CRF

#### 关系抽取
- 监督学习方法
- 远程监督方法
- 联合抽取

### 2. 知识融合
整合来自不同来源的知识

#### 实体对齐
- 相似度计算
- 表示学习

#### 冲突检测
- 投票策略
- 置信度加权

### 3. 知识存储

#### RDF图数据库
- Apache Jena
- Virtuoso

#### 属性图数据库
- Neo4j
- Neptune
' WHERE name = '知识图谱构建';

UPDATE kg_knowledge_point SET content = '## 知识表示学习

### 什么是知识表示学习
将知识图谱中的实体和关系映射到低维稠密向量空间。

### 经典模型

#### TransE
核心思想：h + r ≈ t
```
距离 = ||h + r - t||
```

适用一对一关系

#### TransH
让实体在不同关系下有不同表示

#### TransR
实体和关系在不同空间

#### TransD
动态映射矩阵

### 评估任务

#### 链接预测
预测缺失的三元组
- 预测头实体：(? , r , t)
- 预测尾实体：(h , r , ?)

#### 三元组分类
判断三元组是否正确
' WHERE name = '知识表示学习';

UPDATE kg_knowledge_point SET content = '## AI伦理概述

### 什么是AI伦理
AI伦理是研究AI开发和使用过程中道德问题的学科。

### 核心原则

#### 1. 有益性(Beneficence)
- AI应该造福人类
- 促进人类福祉

#### 2. 非伤害性(Non-maleficence)
- 不伤害人类
- 尊重人类权利

#### 3. 自主性(Autonomy)
- 尊重人类决策权
- 人类保持控制

#### 4. 公正性(Justice)
- 公平分配利益
- 避免歧视和偏见

#### 5. 可解释性(Explainability)
- AI决策可理解
- 过程透明

### 伦理困境
1. **电车难题**：自动驾驶决策
2. **隐私vs便利**：数据使用边界
3. **就业vs效率**：自动化影响
' WHERE name = 'AI伦理概述';

UPDATE kg_knowledge_point SET content = '## 算法偏见与公平

### 什么是算法偏见
AI系统在决策中对某些群体产生系统性不公平。

### 偏见来源

#### 1. 数据偏见
- 训练数据不平衡
- 历史偏见延续
- 标注质量差异

#### 2. 算法偏见
- 特征选择偏差
- 模型假设偏差
- 优化目标偏差

### 公平性定义

#### 人口统计学公平
对不同群体应有相同预测率

#### 均等机会
对相同条件的个体应有相同预测

#### 校准公平
预测概率应与实际概率一致

### 解决方案

#### 数据层面
1. 数据平衡和增强
2. 偏见检测和修正
3. 公平性数据收集

#### 算法层面
1. 公平性约束优化
2. 对抗去偏见
3. 多任务学习
' WHERE name = '算法偏见与公平';

UPDATE kg_knowledge_point SET content = '## AI安全与对抗攻击

### 对抗攻击类型

#### 1. 对抗样本(Adversarial Examples)
在输入中添加人类难以察觉的扰动，导致模型错误

```
x_adv = x + ε·sign(∇_x J(θ, x, y))
```

#### 2. 数据投毒(Data Poisoning)
在训练数据中植入恶意样本

#### 3. 模型倒库(Model Inversion)
从模型输出恢复训练数据

#### 4. 模型劫持(Model Hijacking)
将恶意逻辑注入模型

### 防御方法

#### 1. 对抗训练(Adversarial Training)
在训练中加入对抗样本

#### 2. 输入预处理
- 特征压缩
- 随机化
- 输入验证

#### 3. 模型加固
- 蒸馏防御
- 正则化
- 集成方法
' WHERE name = 'AI安全与对抗攻击';

UPDATE kg_knowledge_point SET content = '## AI可解释性

### 为什么需要可解释性

1. **调试和改进**：理解模型错误原因
2. **信任建立**：用户信任AI决策
3. **合规要求**：法规要求解释
4. **公平性**：检测偏见
5. **知识发现**：从模型中提取知识

### 可解释性分类

#### 事前解释(Intrinsic)
模型本身可解释
- 决策树
- 线性回归
- 规则学习

#### 事后解释(Post-hoc)
训练后添加解释
- 特征重要性
- 注意力可视化
- 代理模型

### 技术方法

#### 1. 特征重要性
- SHAP值
- LIME
- Permutation Importance

#### 2. 注意力可视化
- NLP中的注意力权重
- 计算机视觉中的热力图
' WHERE name = 'AI可解释性';

UPDATE kg_knowledge_point SET content = '## 隐私保护与联邦学习

### 隐私威胁

#### 1. 数据泄露
- 训练数据包含敏感信息
- 模型记忆训练数据

#### 2. 成员推断攻击
判断样本是否在训练集中

#### 3. 模型反演
从模型恢复训练样本

### 隐私保护技术

#### 1. 差分隐私(Differential Privacy)
在数据或计算中添加噪声

#### 2. 联邦学习(Federated Learning)
分布式训练，保护数据本地化
```
客户端训练 → 本地更新 → 参数聚合 → 全局模型
```

#### 3. 安全多方计算(MPC)
多方协作计算，不暴露原始数据

#### 4. 同态加密
对加密数据直接计算

### 联邦学习框架
- TensorFlow Federated
- PySyft
- FATE
' WHERE name = '隐私保护与联邦学习';
