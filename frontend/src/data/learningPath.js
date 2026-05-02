export const learningPathData = {
  name: 'Python到人工智能学习路线',
  children: [
    {
      name: 'Python编程基础',
      children: [
        { name: 'Python入门', children: ['变量与数据类型', '运算符与表达式', '控制流程', '函数基础'] },
        { name: '数据结构', children: ['列表与元组', '字典与集合', '字符串处理', '列表推导式'] },
        { name: '函数进阶', children: ['参数传递', 'lambda表达式', '装饰器', '生成器'] },
        { name: '面向对象', children: ['类与对象', '继承与多态', '魔术方法', '设计模式'] },
        { name: '异常与文件', children: ['异常处理', '文件操作', 'JSON处理', '上下文管理器'] }
      ]
    },
    {
      name: 'Python进阶技能',
      children: [
        { name: '模块与包', children: ['import机制', 'pip包管理', '虚拟环境', '项目结构'] },
        { name: '并发编程', children: ['多线程', '多进程', '异步编程', '并发框架'] },
        { name: '测试与调试', children: ['单元测试', '调试技巧', '性能分析', '日志管理'] },
        { name: '网络编程', children: ['Socket编程', 'HTTP协议', 'API调用', '爬虫基础'] }
      ]
    },
    {
      name: '数据处理与分析',
      children: [
        { name: 'NumPy', children: ['数组操作', '矩阵运算', '广播机制', '随机数生成'] },
        { name: 'Pandas', children: ['Series与DataFrame', '数据清洗', '数据聚合', '时间序列'] },
        { name: '数据可视化', children: ['Matplotlib', 'Seaborn', 'Plotly', '交互图表'] },
        { name: '统计分析', children: ['描述性统计', '假设检验', '相关性分析', '回归分析'] }
      ]
    },
    {
      name: '机器学习',
      children: [
        { name: '监督学习', children: ['线性回归', '逻辑回归', '决策树', '随机森林', 'SVM'] },
        { name: '无监督学习', children: ['K-Means', '层次聚类', 'PCA', '异常检测'] },
        { name: '模型评估', children: ['交叉验证', '网格搜索', '性能指标', '模型选择'] },
        { name: '特征工程', children: ['特征缩放', '特征选择', '特征提取', '降维技术'] }
      ]
    },
    {
      name: '深度学习',
      children: [
        { name: '神经网络基础', children: ['感知机', '激活函数', '反向传播', '梯度下降'] },
        { name: 'TensorFlow/PyTorch', children: ['张量操作', '自动微分', '模型构建', '训练流程'] },
        { name: '卷积神经网络', children: ['卷积层', '池化层', '经典架构', '迁移学习'] },
        { name: '循环神经网络', children: ['RNN', 'LSTM', 'GRU', '文本处理'] },
        { name: 'Transformer', children: ['注意力机制', 'BERT', 'GPT', '预训练模型'] }
      ]
    },
    {
      name: 'AI应用实践',
      children: [
        { name: '计算机视觉', children: ['图像分类', '目标检测', '语义分割', '人脸识别'] },
        { name: '自然语言处理', children: ['文本分类', '命名实体识别', '机器翻译', '问答系统'] },
        { name: 'AI模型部署', children: ['模型压缩', 'ONNX', '服务化部署', '边缘计算'] },
        { name: 'AI辅助编程', children: ['CodeBuddy', 'Copilot', '代码生成', '代码审查'] }
      ]
    },
    {
      name: 'AI大模型应用',
      children: [
        { name: '大模型基础', children: ['LLM原理', 'Prompt工程', 'Token配置', '上下文学习'] },
        { name: 'RAG技术', children: ['向量数据库', 'Embedding', '检索增强', '知识库构建'] },
        { name: 'Agent开发', children: ['Agent架构', '工具调用', '记忆系统', '多Agent协作'] },
        { name: '行业应用', children: ['智能客服', '内容生成', '数据分析', '代码助手'] }
      ]
    }
  ]
}

export const learningPathNodes = [
  { level: 0, name: 'Python编程基础', color: '#409EFF', icon: 'el-icon-edit' },
  { level: 0, name: 'Python进阶技能', color: '#67C23A', icon: 'el-icon-s-tools' },
  { level: 0, name: '数据处理与分析', color: '#E6A23C', icon: 'el-icon-data-analysis' },
  { level: 0, name: '机器学习', color: '#F56C6C', icon: 'el-icon-s-marketing' },
  { level: 0, name: '深度学习', color: '#909399', icon: 'el-icon-s-grid' },
  { level: 0, name: 'AI应用实践', color: '#b37feb', icon: 'el-icon-s-platform' },
  { level: 0, name: 'AI大模型应用', color: '#36d1dc', icon: 'el-icon-cpu' }
]

export function getNodeConfig(nodeName, level = 0) {
  const configs = {
    'Python编程基础': { color: '#409EFF', bgColor: '#ecf5ff' },
    'Python进阶技能': { color: '#67C23A', bgColor: '#f0f9eb' },
    '数据处理与分析': { color: '#E6A23C', bgColor: '#fdf6ec' },
    '机器学习': { color: '#F56C6C', bgColor: '#fef0f0' },
    '深度学习': { color: '#909399', bgColor: '#f4f4f5' },
    'AI应用实践': { color: '#b37feb', bgColor: '#f9f0ff' },
    'AI大模型应用': { color: '#36d1dc', bgColor: '#ecf8f8' }
  }
  return configs[nodeName] || { color: '#409EFF', bgColor: '#ecf5ff' }
}