-- 更新知识点外部链接 - 真实的学习资源

-- 人工智能的定义
UPDATE kg_knowledge_point SET
  resource_type = 'course',
  introduction = '## 什么是人工智能\n\n人工智能(Artificial Intelligence)是研究开发用于模拟、延伸和扩展人的智能的理论、方法、技术及应用系统的一门新的技术科学。\n\n### 强弱人工智能\n\n- **弱人工智能**：专注于特定任务，如语音助手、图像识别\n- **强人工智能**：具有通用智能，能像人类一样思考和推理（目前仍是研究目标）\n\n### 核心目标\n1. 知识推理：模拟人类的逻辑推理能力\n2. 自动学习：从数据中自动获取知识\n3. 智能交互：自然地与人类进行交流',
  evaluation = '### 学习难度\n\n**难度**：入门级\n\n### 学习建议\n\n1. **适合人群**：零基础学习者，对AI感兴趣的任何人\n2. **学习路线**：建议先通过视频课程了解AI整体轮廓，再深入各个细分领域\n3. **前置知识**：不需要编程基础，但了解Python会有帮助\n4. **推荐资源**：优先观看吴恩达教授的AI课程，非常适合入门',
  external_links = '[{"title":"吴恩达AI课程","url":"https://www.coursera.org/learn/introduction-to-ai","description":"吴恩达教授开设的AI入门课程，讲解清晰易懂","icon":"el-icon-video-camera","rating":5,"tag":"必看课程","featured":true},{"title":"人工智能导论-北大","url":"https://www.icourse163.org/course/PKU-1002534002","description":"北京大学人工智能导论课程","icon":"el-icon-reading","rating":5,"tag":"中国大学MOOC"},{"title":"AI for Everyone","url":"https://www.coursera.org/learn/ai-for-everyone","description":"吴恩达教授的AI普及课程，非技术背景也能学习","icon":"el-icon-video-camera","rating":5,"tag":"通俗易懂"}]'
WHERE name = '人工智能的定义';

-- 人工智能的发展历程
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 人工智能发展历程\n\n### 萌芽期（1940-1956）\n- 1943年：McCulloch和Pitts提出神经元模型\n- 1950年：图灵发表《计算机器与智能》\n- 1956年：达特茅斯会议，AI正式诞生\n\n### 三次浪潮\n- **第一次(1956-1974)**：符号主义盛行\n- **第二次(1980-1987)**：专家系统兴起\n- **第三次(1993-至今)**：深度学习突破',
  evaluation = '### 学习建议\n\n这部分内容适合作为历史背景了解，不需要深入研究细节。',
  external_links = '[{"title":"图灵测试介绍","url":"https://en.wikipedia.org/wiki/Turing_test","description":"维基百科关于图灵测试的详细介绍","icon":"el-icon-document","rating":4,"tag":"参考文档"},{"title":"AI历史Timeline","url":"https://en.wikipedia.org/wiki/History_of_artificial_intelligence","description":"人工智能发展史完整时间线","icon":"el-icon-document","rating":4,"tag":"维基百科"}]'
WHERE name = '人工智能的发展历程';

-- 机器学习概述
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 什么是机器学习\n\n机器学习是人工智能的一个分支，通过算法让计算机系统能够从数据中"学习"，而不需要明确的程序代码。\n\n### 三种学习类型\n\n1. **监督学习**：使用有标签的数据进行训练\n2. **无监督学习**：从无标签数据中发现模式\n3. **强化学习**：通过与环境交互学习最优策略\n\n### 工作流程\n\n数据收集 → 数据预处理 → 特征工程 → 模型训练 → 模型评估 → 部署',
  evaluation = '### 学习难度\n\n**难度**：入门到基础\n\n### 学习建议\n\n1. **先修知识**：高中数学基础，了解概率和统计基本概念\n2. **学习路线**：建议从Python基础开始，再学习NumPy、Pandas，最后学习机器学习算法\n3. **实践项目**：推荐从Kaggle入门级比赛开始，如Titanic生存预测\n4. **推荐课程**：吴恩达机器学习课程是经典入门课程',
  external_links = '[{"title":"吴恩达机器学习","url":"https://www.coursera.org/learn/machine-learning","description":"斯坦福大学教授吴恩达开设的经典机器学习课程","icon":"el-icon-video-camera","rating":5,"tag":"必看课程","featured":true},{"title":"Scikit-learn官方文档","url":"https://scikit-learn.org/stable/","description":"Python机器学习库的官方文档","icon":"el-icon-document","rating":5,"tag":"官方文档"},{"title":"Kaggle入门课程","url":"https://www.kaggle.com/learn","description":"Kaggle提供的免费机器学习入门课程","icon":"el-icon-connection","rating":4,"tag":"实践"}]'
WHERE name = '机器学习概述';

-- 监督学习详解
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 监督学习\n\n使用已标注的训练数据学习输入到输出的映射关系。\n\n### 分类问题\n预测离散标签\n- 二分类：是/否、垃圾邮件/正常邮件\n- 多分类：图片分类、疾病诊断\n\n### 回归问题\n预测连续值\n- 房价预测、股票价格、温度预测',
  evaluation = '### 学习难度\n\n**难度**：基础\n\n### 学习建议\n\n1. **算法选择**：分类问题常用逻辑回归、决策树、SVM；回归问题常用线性回归、随机森林\n2. **实践工具**：sklearn是最常用的Python机器学习库\n3. **评估指标**：分类用准确率、精确率、召回率；回归用MSE、MAE、R²',
  external_links = '[{"title":"sklearn监督学习","url":"https://scikit-learn.org/stable/supervised_learning.html","description":"sklearn监督学习算法文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true},{"title":"监督学习算法对比","url":"https://scikit-learn.org/stable/auto_examples/classification/plot_classifier_comparison.html","description":"各种分类算法对比示例","icon":"el-icon-connection","rating":4,"tag":"示例代码"}]'
WHERE name = '监督学习详解';

-- 无监督学习详解
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 无监督学习\n\n从未标注的数据中发现模式和结构。\n\n### 主要任务\n\n1. **聚类**：将相似样本分到同一簇（K-means、层次聚类）\n2. **降维**：减少特征数量同时保留信息（PCA、t-SNE）\n3. **异常检测**：识别异常数据点\n4. **关联规则**：发现数据项之间的关系',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **聚类入门**：K-means是最简单实用的聚类算法\n2. **降维必学**：PCA是基础，必须掌握\n3. **评估方法**：聚类用轮廓系数，降维用累计方差解释率',
  external_links = '[{"title":"sklearn无监督学习","url":"https://scikit-learn.org/stable/unsupervised_learning.html","description":"sklearn无监督学习算法文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true},{"title":"聚类算法对比","url":"https://scikit-learn.org/stable/auto_examples/cluster/plot_cluster_comparison.html","description":"各种聚类算法对比","icon":"el-icon-connection","rating":4,"tag":"可视化"}]'
WHERE name = '无监督学习详解';

-- 深度学习概述
UPDATE kg_knowledge_point SET
  resource_type = 'video',
  introduction = '## 深度学习概述\n\n深度学习是机器学习的一个分支，使用具有多个隐藏层的神经网络来学习数据的层次化表示。\n\n### 核心优势\n\n- **自动特征学习**：无需手工设计特征\n- **端到端学习**：直接从原始数据到输出\n- **可扩展性**：数据越多性能越好\n\n### 主要架构\n\n- CNN：卷积神经网络（图像）\n- RNN/LSTM：循环神经网络（序列）\n- Transformer：当前最流行的架构',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **先修知识**：需要扎实的机器学习基础和线性代数知识\n2. **框架选择**：推荐从PyTorch开始入门\n3. **课程推荐**：李宏毅机器学习课程、刘二大人PyTorch教程\n4. **实践**：学习经典网络结构：LeNet、AlexNet、ResNet',
  external_links = '[{"title":"李宏毅机器学习","url":"https://www.bilibili.com/video/BV1Wv411h7kN","description":"台湾大学李宏毅教授的机器学习与深度学习课程","icon":"el-icon-video-camera","rating":5,"tag":"B站必看","featured":true},{"title":"PyTorch官方教程","url":"https://pytorch.org/tutorials/","description":"PyTorch官方入门教程","icon":"el-icon-document","rating":5,"tag":"官方文档"},{"title":"Deep Learning Book","url":"https://www.deeplearningbook.org/","description":"深度学习经典教材（在线免费阅读）","icon":"el-icon-reading","rating":5,"tag":"经典教材"}]'
WHERE name = '深度学习概述';

-- CNN
UPDATE kg_knowledge_point SET
  resource_type = 'course',
  introduction = '## 卷积神经网络(CNN)\n\n专门用于处理网格结构数据（图像）的神经网络。\n\n### 核心组件\n\n- **卷积层**：使用卷积核提取特征\n- **池化层**：减少空间尺寸，降低计算量\n- **全连接层**：进行分类或回归',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **理论学习**：先理解卷积、池化的数学原理\n2. **实践项目**：从LeNet-5开始，实现MNIST手写数字识别\n3. **进阶学习**：学习ResNet的残差连接原理',
  external_links = '[{"title":"CS231n卷积神经网络","url":"http://cs231n.stanford.edu/","description":"斯坦福大学计算机视觉课程","icon":"el-icon-reading","rating":5,"tag":"经典课程","featured":true},{"title":"CNN Explainer","url":"https://poloclub.github.io/cnn-explainer/","description":"交互式CNN可视化解释器","icon":"el-icon-tools","rating":5,"tag":"可视化工具"},{"title":"PyTorch CNN教程","url":"https://pytorch.org/tutorials/beginner/blitz/cifar10_tutorial.html","description":"PyTorch图像分类实战教程","icon":"el-icon-video-camera","rating":4,"tag":"实践"}]'
WHERE name = '卷积神经网络CNN';

-- RNN
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 循环神经网络(RNN)\n\n专门用于处理序列数据的神经网络。\n\n### 基本结构\n\n- 时间步：处理序列中的每个元素\n- 隐藏状态：记住之前的信息\n- 输出：基于当前输入和之前的状态',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **基础概念**：理解序列数据处理的基本思想\n2. **LSTM/GRU**：标准RNN有梯度消失问题，LSTM和GRU是改进版本\n3. **应用场景**：机器翻译、文本生成、语音识别',
  external_links = '[{"title":"Colah's Blog - LSTM","url":"https://colah.github.io/posts/2015-08-Understanding-LSTMs/","description":"LSTM详细图解教程","icon":"el-icon-document","rating":5,"tag":"必看教程","featured":true},{"title":"Karpathy的RNN博客","url":"https://karpathy.github.io/2015/05/21/rnn-effectiveness/","description":"Karpathy写的RNN与字符级语言模型","icon":"el-icon-document","rating":5,"tag":"经典博客"}]'
WHERE name = '循环神经网络RNN';

-- Transformer
UPDATE kg_knowledge_point SET
  resource_type = 'tool',
  introduction = '## Transformer架构\n\n基于注意力机制的神经网络架构，彻底改变了NLP领域。\n\n### 核心组件\n\n- **自注意力机制**：让模型关注输入的不同部分\n- **位置编码**：为序列添加位置信息\n- **多头注意力**：并行计算多个注意力',
  evaluation = '### 学习难度\n\n**难度**：高级\n\n### 学习建议\n\n1. **先修知识**：需要了解RNN和注意力机制基础\n2. **论文阅读**：建议阅读原论文"Attention Is All You Need"\n3. **代码实现**：推荐学习Hugging Face Transformers库',
  external_links = '[{"title":"Attention Is All You Need","url":"https://arxiv.org/abs/1706.03762","description":"Transformer原论文","icon":"el-icon-document","rating":5,"tag":"必读论文","featured":true},{"title":"Hugging Face","url":"https://huggingface.co/","description":"最大的开源NLP模型库","icon":"el-icon-tools","rating":5,"tag":"工具库"},{"title":"The Illustrated Transformer","url":"https://jalammar.github.io/illustrated-transformer/","description":"Transformer图解教程","icon":"el-icon-document","rating":5,"tag":"图解教程"}]'
WHERE name = 'Transformer架构';

-- 优化算法
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 优化算法\n\n用于训练神经网络的优化方法。\n\n### 经典算法\n\n- **SGD**：随机梯度下降\n- **Momentum**：动量加速\n- **Adam**：结合Momentum和RMSProp，是最常用的优化器',
  evaluation = '### 学习难度\n\n**难度**：基础到进阶\n\n### 学习建议\n\n1. **入门**：从SGD开始，理解梯度下降基本原理\n2. **工程实践**：大多数情况下Adam效果很好，是默认选择\n3. **学习率**：学习率是最重要的超参数，需要仔细调节',
  external_links = '[{"title":"优化算法对比","url":"https://ruder.io/optimizing-gradient-descent/","description":"各种优化算法对比","icon":"el-icon-document","rating":5,"tag":"必看教程","featured":true},{"title":"PyTorch优化器文档","url":"https://pytorch.org/docs/stable/optim.html","description":"PyTorch优化器API文档","icon":"el-icon-document","rating":4,"tag":"官方文档"}]'
WHERE name = '优化算法';

-- NLP概述
UPDATE kg_knowledge_point SET
  resource_type = 'course',
  introduction = '## 自然语言处理概述\n\n研究如何让计算机理解和生成人类语言。\n\n### 主要任务\n\n- **文本分类**：垃圾邮件检测、情感分析\n- **机器翻译**：语言之间的转换\n- **问答系统**：回答用户问题\n- **文本生成**：自动写作、对话',
  evaluation = '### 学习难度\n\n**难度**：基础到进阶\n\n### 学习建议\n\n1. **入门**：从文本分类等简单任务开始\n2. **工具**：学习Hugging Face Transformers库\n3. **课程**：Hugging Face提供免费NLP课程',
  external_links = '[{"title":"Hugging Face NLP课程","url":"https://huggingface.co/learn/nlp-course","description":"Hugging Face提供的免费NLP课程","icon":"el-icon-video-camera","rating":5,"tag":"免费课程","featured":true},{"title":"中文NLP资源","url":"https://github.com/fighting411/ChineseNLP","description":"中文NLP资源汇总","icon":"el-icon-connection","rating":4,"tag":"资源汇总"}]'
WHERE name = 'NLP概述';

-- 词向量表示
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 词向量表示\n\n将文本转换为数值向量的技术。\n\n### 发展历程\n\n1. **One-Hot**：简单但维度高\n2. **Word2Vec**：分布式表示\n3. **预训练模型**：BERT、GPT等',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **Word2Vec**：理解CBOW和Skip-gram两种模型\n2. **预训练模型**：BERT是必须掌握的概念\n3. **工具**：gensim训练Word2Vec，Hugging Face使用预训练模型',
  external_links = '[{"title":"Word2Vec论文","url":"https://arxiv.org/abs/1301.3781","description":"Word2Vec原论文","icon":"el-icon-document","rating":5,"tag":"必读论文","featured":true},{"title":" gensim Word2Vec教程","url":"https://radimrehurek.com/gensim/models/word2vec.html","description":"gensim库Word2Vec使用教程","icon":"el-icon-document","rating":4,"tag":"教程"}]'
WHERE name = '词向量表示';

-- 文本分类
UPDATE kg_knowledge_point SET
  resource_type = 'project',
  introduction = '## 文本分类\n\n将文本分配到预定义类别的任务。\n\n### 应用场景\n\n- 垃圾邮件检测\n- 情感分析\n- 新闻分类\n- 意图识别',
  evaluation = '### 学习难度\n\n**难度**：基础\n\n### 学习建议\n\n1. **传统方法**：TF-IDF + 分类器（如SVM）\n2. **深度学习**：TextCNN、BERT等\n3. **实践**：从Kaggle竞赛开始',
  external_links = '[{"title":"Kaggle文本分类竞赛","url":"https://www.kaggle.com/competitions?search=text+classification","description":"Kaggle文本分类相关竞赛","icon":"el-icon-connection","rating":5,"tag":"实践项目","featured":true},{"title":"Hugging Face文本分类","url":"https://huggingface.co/tasks/text-classification","description":"Hugging Face文本分类指南","icon":"el-icon-document","rating":4,"tag":"官方指南"}]'
WHERE name = '文本分类';

-- 知识图谱概述
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 知识图谱概述\n\n用图结构表示知识的语义网络。\n\n### 核心元素\n\n- **实体**：现实世界的事物\n- **关系**：实体之间的联系\n- **三元组**：知识的基本单元（头实体, 关系, 尾实体）',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **基础概念**：理解实体、关系、三元组的概念\n2. **应用场景**：搜索引擎、问答系统\n3. **工具**：Neo4j是常用的图数据库',
  external_links = '[{"title":"Schema.org","url":"https://schema.org/","description":"知识图谱 schema 标准","icon":"el-icon-document","rating":4,"tag":"标准","featured":true},{"title":"Neo4j图数据库","url":"https://neo4j.com/","description":"最流行的图数据库","icon":"el-icon-tools","rating":5,"tag":"工具"}]'
WHERE name = '知识图谱概述';

-- AI伦理概述
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## AI伦理概述\n\n研究AI开发和使用过程中的道德问题。\n\n### 核心原则\n\n- **有益性**：AI应该造福人类\n- **非伤害性**：不伤害人类\n- **公正性**：避免歧视和偏见\n- **可解释性**：AI决策可理解',
  evaluation = '### 学习难度\n\n**难度**：入门\n\n### 学习建议\n\n这部分内容适合作为补充知识了解，AI伦理日益重要，建议关注。',
  external_links = '[{"title":"AI伦理原则","url":"https://en.wikipedia.org/wiki/Ethics_of_artificial_intelligence","description":"维基百科AI伦理词条","icon":"el-icon-document","rating":4,"tag":"参考文档"},{"title":"IEEE AI伦理标准","url":"https://standards.ieee.org/industry/conn_op/ecosystem.html","description":"IEEE AI伦理标准","icon":"el-icon-document","rating":4,"tag":"标准"}]'
WHERE name = 'AI伦理概述';

-- AI可解释性
UPDATE kg_knowledge_point SET
  resource_type = 'tool',
  introduction = '## AI可解释性\n\n让AI决策过程可理解和可追溯。\n\n### 为什么重要\n\n- 调试和改进模型\n- 建立用户信任\n- 满足法规要求\n- 检测偏见',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\n1. **SHAP**：最常用的解释工具\n2. **LIME**：局部解释方法\n3. **实践**：在sklearn和PyTorch中都有集成',
  external_links = '[{"title":"SHAP文档","url":"https://shap.readthedocs.io/en/latest/index.html","description":"SHAP值计算库官方文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true},{"title":"Interpretable ML Book","url":"https://christophm.github.io/interpretable-ml-book/","description":"可解释机器学习在线书籍","icon":"el-icon-reading","rating":5,"tag":"免费书籍"}]'
WHERE name = 'AI可解释性';

-- 线性回归
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 线性回归\n\n最基础的机器学习算法，用于预测连续值。\n\n### 数学形式\n\ny = wx + b\n\n### 损失函数\n\n均方误差(MSE)',
  evaluation = '### 学习难度\n\n**难度**：入门\n\n### 学习建议\n\n线性回归是最简单的机器学习算法，适合作为入门第一个学习的算法。',
  external_links = '[{"title":"sklearn线性回归","url":"https://scikit-learn.org/stable/modules/linear_model.html","description":"sklearn线性模型文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '线性回归';

-- 逻辑回归
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 逻辑回归\n\n用于二分类问题的分类算法。\n\n### Sigmoid函数\n\n将线性输出映射到(0,1)区间，表示概率。',
  evaluation = '### 学习难度\n\n**难度**：入门\n\n### 学习建议\n\n逻辑回归虽然名字带"回归"，实际上是分类算法，是最基础的分类算法之一。',
  external_links = '[{"title":"sklearn逻辑回归","url":"https://scikit-learn.org/stable/modules/linear_model.html#logistic-regression","description":"sklearn逻辑回归文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '逻辑回归';

-- 决策树
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 决策树\n\n通过树形结构进行决策的算法。\n\n### 划分标准\n\n- 信息增益\n- 基尼系数',
  evaluation = '### 学习难度\n\n**难度**：基础\n\n### 学习建议\n\n决策树易于理解和解释，是很好的入门算法。',
  external_links = '[{"title":"sklearn决策树","url":"https://scikit-learn.org/stable/modules/tree.html","description":"sklearn决策树文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '决策树';

-- 支持向量机
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 支持向量机(SVM)\n\n通过寻找最优超平面进行分类的算法。\n\n### 核函数\n\n使SVM能够处理非线性问题',
  evaluation = '### 学习难度\n\n**难度**：进阶\n\n### 学习建议\n\nSVM是经典的分类算法，在小样本数据上表现很好。',
  external_links = '[{"title":"sklearn SVM","url":"https://scikit-learn.org/stable/modules/svm.html","description":"sklearn SVM文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '支持向量机';

-- K-means
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## K-means聚类\n\n最常用的聚类算法之一。\n\n### 算法步骤\n\n1. 随机选择K个质心\n2. 分配样本到最近质心\n3. 更新质心\n4. 重复直到收敛',
  evaluation = '### 学习难度\n\n**难度**：入门\n\n### 学习建议\n\nK-means是最简单实用的聚类算法，适合作为第一个学习的聚类算法。',
  external_links = '[{"title":"sklearn K-means","url":"https://scikit-learn.org/stable/modules/clustering.html#k-means","description":"sklearn K-means文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = 'k-means算法';

-- PCA
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 主成分分析(PCA)\n\n最常用的降维技术。\n\n### 核心思想\n\n找到数据中方差最大的方向，将数据投影到这些方向上。',
  evaluation = '### 学习难度\n\n**难度**：基础\n\n### 学习建议\n\nPCA是必须掌握的基础降维方法，在数据预处理中经常使用。',
  external_links = '[{"title":"sklearn PCA","url":"https://scikit-learn.org/stable/modules/decomposition.html#pca","description":"sklearn PCA文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '主成分分析(PCA)';

-- 混淆矩阵
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 混淆矩阵\n\n分类结果的可视化表格。\n\n### 四个指标\n\n- TP：真正例\n- TN：真负例\n- FP：假正例\n- FN：假负例',
  evaluation = '### 学习难度\n\n**难度**：入门\n\n### 学习建议\n\n混淆矩阵是评估分类模型的基础，必须掌握。',
  external_links = '[{"title":"sklearn confusion_matrix","url":"https://scikit-learn.org/stable/modules/model_evaluation.html#confusion-matrix","description":"sklearn混淆矩阵文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '混淆矩阵';

-- 交叉验证
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 交叉验证\n\n评估模型泛化能力的方法。\n\n### K折交叉验证\n\n将数据分为K份，轮流作为验证集。',
  evaluation = '### 学习难度\n\n**难度**：基础\n\n### 学习建议\n\n交叉验证是模型评估的重要方法，K折交叉验证是最常用的。',
  external_links = '[{"title":"sklearn交叉验证","url":"https://scikit-learn.org/stable/modules/cross_validation.html","description":"sklearn交叉验证文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '交叉验证';
