-- 更新知识点资源类型和外部链接
UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## 什么是机器学习\n\n机器学习是人工智能的一个分支，通过算法让计算机系统能够从数据中"学习"，而不需要明确的程序代码。\n\n### 核心概念\n\n- **监督学习**：使用有标签的数据进行训练\n- **无监督学习**：从无标签数据中发现模式\n- **强化学习**：通过与环境交互学习最优策略\n\n### 应用场景\n\n机器学习广泛应用于推荐系统、图像识别、自然语言处理、金融风控等领域。',
  evaluation = '### 难度评价\n\n**难度**：入门级，适合初学者\n\n### 学习建议\n\n1. **先修知识**：建议具备高中数学基础，了解概率和统计基本概念\n2. **学习路线**：建议从Python基础开始，再学习NumPy、Pandas等数据处理库，最后进入机器学习算法学习\n3. **实践项目**：推荐从Kaggle入门级比赛开始，如Titanic生存预测\n4. **资源推荐**：推荐观看吴恩达机器学习课程，配合Scikit-learn官方文档实践',
  external_links = '[{"title":"吴恩达机器学习课程","url":"https://www.coursera.org/learn/machine-learning","description":"斯坦福大学教授吴恩达开设的经典机器学习课程","icon":"el-icon-video-camera","rating":5,"tag":"必看视频","featured":true},{"title":"Scikit-learn官方文档","url":"https://scikit-learn.org/stable/","description":"Python机器学习库的官方文档","icon":"el-icon-document","rating":5,"tag":"官方文档"},{"title":"Kaggle入门","url":"https://www.kaggle.com/learn","description":"Kaggle提供的免费机器学习入门课程","icon":"el-icon-connection","rating":4,"tag":"实践"}]'
WHERE name = '机器学习概述';

UPDATE kg_knowledge_point SET
  resource_type = 'video',
  introduction = '## 深度学习概述\n\n深度学习是机器学习的一个分支，使用具有多个隐藏层的神经网络来学习数据的层次化表示。\n\n### 主要架构\n\n- **CNN**：卷积神经网络，用于图像处理\n- **RNN/LSTM**：循环神经网络，用于序列数据\n- **Transformer**：当前最流行的架构，用于NLP和图像',
  evaluation = '### 难度评价\n\n**难度**：进阶\n\n### 学习建议\n\n1. **先修知识**：需要扎实的机器学习基础和线性代数知识\n2. **框架选择**：推荐从PyTorch开始入门\n3. **学习资源**：推荐李宏毅机器学习课程、B站刘二大人PyTorch教程',
  external_links = '[{"title":"李宏毅机器学习课程","url":"https://www.bilibili.com/video/BV1Wv411h7kN","description":"台湾大学李宏毅教授的机器学习与深度学习课程","icon":"el-icon-video-camera","rating":5,"tag":"B站视频","featured":true},{"title":"PyTorch官方教程","url":"https://pytorch.org/tutorials/","description":"PyTorch官方入门教程","icon":"el-icon-document","rating":5,"tag":"官方文档"},{"title":"Papers With Code","url":"https://paperswithcode.com/","description":"最新论文及其代码实现","icon":"el-icon-connection","rating":4,"tag":"论文"}]'
WHERE name = '深度学习概述';

UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## CNN卷积神经网络\n\n卷积神经网络是一种专门用于处理具有网格结构数据（如图像）的神经网络。\n\n### 核心组件\n\n- **卷积层**：使用卷积核提取特征\n- **池化层**：减少空间尺寸，降低计算量\n- **全连接层**：进行分类或回归',
  evaluation = '### 难度评价\n\n**难度**：进阶\n\n### 学习建议\n\n1. **理论学习**：先理解卷积、池化的数学原理\n2. **实践项目**：从LeNet-5开始，实现MNIST手写数字识别\n3. **进阶学习**：学习ResNet的残差连接原理',
  external_links = '[{"title":"CS231n卷积神经网络","url":"http://cs231n.stanford.edu/","description":"斯坦福大学计算机视觉课程","icon":"el-icon-reading","rating":5,"tag":"课程","featured":true},{"title":"CNN Explainer","url":"https://poloclub.github.io/cnn-explainer/","description":"交互式CNN可视化解释器","icon":"el-icon-tools","rating":5,"tag":"可视化工具"}]'
WHERE name = '卷积神经网络CNN';

UPDATE kg_knowledge_point SET
  resource_type = 'course',
  introduction = '## 人工智能的定义\n\n人工智能是计算机科学的一个分支，旨在创造能够模拟、延伸和扩展人类智能的系统。',
  evaluation = '### 难度评价\n\n**难度**：入门\n\n### 学习建议\n\n建议先通过视频课程了解AI整体轮廓，再深入各个细分领域。',
  external_links = '[{"title":"人工智能导论","url":"https://www.icourse163.org/course/ZJU-449001","description":"浙江大学人工智能导论课程","icon":"el-icon-reading","rating":5,"tag":"中国大学MOOC","featured":true},{"title":"MIT人工智能课程","url":"https://ocw.mit.edu/courses/electrical-engineering-and-computer-science/6-034-artificial-intelligence-fall-2010/","description":"MIT人工智能基础课程","icon":"el-icon-reading","rating":5,"tag":"国外课程"}]'
WHERE name = '人工智能的定义';

UPDATE kg_knowledge_point SET
  resource_type = 'tool',
  introduction = '## Transformer架构\n\nTransformer是一种基于注意力机制的神经网络架构，彻底改变了自然语言处理领域。\n\n### 核心组件\n\n- **自注意力机制**：让模型关注输入的不同部分\n- **位置编码**：为序列添加位置信息\n- **多头注意力**：并行计算多个注意力',
  evaluation = '### 难度评价\n\n**难度**：高级\n\n### 学习建议\n\n1. **先修知识**：需要了解RNN和注意力机制\n2. **论文阅读**：建议阅读原论文"Attention Is All You Need"\n3. **代码实现**：推荐学习Hugging Face Transformers库',
  external_links = '[{"title":"Attention Is All You Need","url":"https://arxiv.org/abs/1706.03762","description":"Transformer原论文","icon":"el-icon-document","rating":5,"tag":"论文","featured":true},{"title":"Hugging Face","url":"https://huggingface.co/","description":"最大的开源NLP模型库","icon":"el-icon-tools","rating":5,"tag":"工具库"}]'
WHERE name = 'Transformer架构';

UPDATE kg_knowledge_point SET
  resource_type = 'project',
  introduction = '## 线性回归\n\n线性回归是最基础的机器学习算法，用于预测连续值输出。\n\n### 算法步骤\n\n1. 初始化参数\n2. 计算预测值\n3. 计算损失函数\n4. 梯度下降更新参数',
  evaluation = '### 难度评价\n\n**难度**：入门\n\n### 实践建议\n\n推荐使用sklearn实现，并用真实数据集如房价预测进行练习。',
  external_links = '[{"title":"sklearn线性回归","url":"https://scikit-learn.org/stable/modules/linear_model.html","description":"sklearn线性模型文档","icon":"el-icon-document","rating":5,"tag":"官方文档","featured":true}]'
WHERE name = '线性回归';

UPDATE kg_knowledge_point SET
  resource_type = 'document',
  introduction = '## NLP概述\n\n自然语言处理是人工智能的重要分支，研究如何让计算机理解和生成人类语言。\n\n### 主要任务\n\n- 文本分类\n- 情感分析\n- 机器翻译\n- 问答系统',
  evaluation = '### 难度评价\n\n**难度**：基础到进阶\n\n### 学习建议\n\n建议从文本分类等简单任务开始，逐步深入到序列到序列任务。',
  external_links = '[{"title":"Hugging Face NLP课程","url":"https://huggingface.co/learn/nlp-course","description":"Hugging Face提供的免费NLP课程","icon":"el-icon-video-camera","rating":5,"tag":"视频课程","featured":true},{"title":"中文NLP任务","url":"https://github.com/fighting411/ChineseNLP","description":"中文NLP资源汇总","icon":"el-icon-connection","rating":4,"tag":"资源汇总"}]'
WHERE name = 'NLP概述';
