UPDATE kg_knowledge_point SET introduction = '机器学习是人工智能的一个分支，通过算法让计算机系统能够从数据中学习。工作流程：数据收集→数据预处理→特征工程→模型训练→模型评估→部署。三种学习类型：监督学习、无监督学习、强化学习。' WHERE name = '机器学习概述';

UPDATE kg_knowledge_point SET introduction = '深度学习是使用具有多个隐藏层的神经网络来学习数据的层次化表示。核心优势：自动特征学习、端到端学习、通用性。主流架构：CNN用于图像、RNN用于序列、Transformer用于NLP。' WHERE name = '深度学习概述';

UPDATE kg_knowledge_point SET introduction = '卷积神经网络是专门用于处理图像的神经网络。核心组件：卷积层提取特征、池化层降维、全连接层分类。经典网络：LeNet、AlexNet、VGG、ResNet。' WHERE name = '卷积神经网络CNN';

UPDATE kg_knowledge_point SET introduction = '循环神经网络是专门用于处理序列数据的网络。通过隐藏状态记住之前的信息。标准RNN存在梯度消失问题，LSTM和GRU是改进版本。' WHERE name = '循环神经网络RNN';

UPDATE kg_knowledge_point SET introduction = 'Transformer是基于注意力机制的架构，彻底改变了NLP领域。核心组件：自注意力机制、多头注意力、位置编码、前馈网络。是BERT、GPT等大模型的基础。' WHERE name = 'Transformer架构';

UPDATE kg_knowledge_point SET introduction = '自然语言处理是让计算机理解和生成人类语言的技术。主要任务：文本分类、情感分析、机器翻译、问答系统、文本生成。' WHERE name = 'NLP概述';

UPDATE kg_knowledge_point SET introduction = '将文本转换为数值向量的技术。发展：One-Hot→Word2Vec→BERT/ GPT。Word2Vec通过上下文预测词义，BERT通过掩码学习上下文表示。' WHERE name = '词向量表示';

UPDATE kg_knowledge_point SET introduction = '把文本分配到预定义类别的任务。应用：垃圾邮件检测、情感分析、新闻分类。方法：从TF-IDF+SVM到CNN、BERT等深度学习方法。' WHERE name = '文本分类';

UPDATE kg_knowledge_point SET introduction = '用图结构表示知识的语义网络。核心元素：实体、关系、属性、三元组（头实体,关系,尾实体）。应用：搜索引擎、问答系统、推荐系统。' WHERE name = '知识图谱概述';

UPDATE kg_knowledge_point SET introduction = '研究AI开发和使用过程中的道德问题。核心原则：有益性、非伤害性、公正性、可解释性。挑战：隐私保护、算法偏见、责任归属、就业影响。' WHERE name = 'AI伦理概述';

UPDATE kg_knowledge_point SET introduction = '让AI决策过程可理解和可追溯。重要性：调试改进、建立信任、合规要求、检测偏见。方法：SHAP值、LIME、注意力可视化。' WHERE name = 'AI可解释性';

UPDATE kg_knowledge_point SET introduction = '最基础的机器学习算法，用于预测连续值。数学形式y=wx+b，损失函数为均方误差。求解方法：正规方程或梯度下降。' WHERE name = '线性回归';

UPDATE kg_knowledge_point SET introduction = '用于二分类的算法。Sigmoid函数将线性输出映射到(0,1)表示概率。损失函数为二元交叉熵。' WHERE name = '逻辑回归';

UPDATE kg_knowledge_point SET introduction = '通过树形结构进行决策的算法。划分标准：信息增益或基尼系数。算法：ID3、C4.5、CART。' WHERE name = '决策树';

UPDATE kg_knowledge_point SET introduction = '通过寻找最优超平面进行分类的算法。核函数使SVM能处理非线性问题。常用核：线性核、多项式核、RBF核。' WHERE name = '支持向量机';

UPDATE kg_knowledge_point SET introduction = '最常用的聚类算法。步骤：随机选K个质心→分配样本→更新质心→迭代直到收敛。目标是最小化簇内平方误差。' WHERE name = 'k-means算法';

UPDATE kg_knowledge_point SET introduction = '最常用的降维技术。核心思想：找到方差最大的方向，将数据投影上去。步骤：中心化→协方差矩阵→特征值分解→选择主成分。' WHERE name = '主成分分析(PCA)';

UPDATE kg_knowledge_point SET introduction = '分类结果的可视化表格，包含TP/TN/FP/FN四个指标。可计算：准确率、精确率、召回率、F1分数。' WHERE name = '混淆矩阵';

UPDATE kg_knowledge_point SET introduction = '评估模型泛化能力的方法。K折交叉验证：将数据分K份，轮流作为验证集。充分利用有限数据，减少评估偏差。' WHERE name = '交叉验证';

UPDATE kg_knowledge_point SET introduction = '使用有标签数据学习的算法。分类预测离散标签，回归预测连续值。常用算法：线性回归、逻辑回归、决策树、SVM、神经网络。' WHERE name = '监督学习详解';

UPDATE kg_knowledge_point SET introduction = '从未标注数据中发现模式的算法。任务：聚类（K-means）、降维（PCA、t-SNE）、异常检测、关联规则。' WHERE name = '无监督学习详解';

UPDATE kg_knowledge_point SET introduction = '用于训练神经网络的优化算法。经典：SGD、Momentum、AdaGrad、RMSProp、Adam。Adam是默认最优选择。' WHERE name = '优化算法';

UPDATE kg_knowledge_point SET introduction = '生成对抗网络由生成器和判别器组成，通过对抗训练学习。用于图像生成、风格迁移、数据增强。经典模型：DCGAN、WGAN、StyleGAN。' WHERE name = '生成对抗网络GAN';

UPDATE kg_knowledge_point SET introduction = '马尔可夫决策过程是强化学习的数学框架，包含状态、动作、转移概率、奖励、折扣因子。目标是最优化累计折扣奖励。' WHERE name = '马尔可夫决策过程';

UPDATE kg_knowledge_point SET introduction = '深度Q网络将深度学习与Q-Learning结合。关键技术：经验回放打破数据相关性，目标网络稳定训练。用于Atari游戏等。' WHERE name = '深度Q网络DQN';
