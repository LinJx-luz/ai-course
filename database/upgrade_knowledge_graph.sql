-- 知识图谱四级结构升级脚本
-- 执行前请先备份数据

USE ai_course_system;

-- 1. 创建根节点表（顶级节点：人工智能）
CREATE TABLE IF NOT EXISTS kg_root (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '根节点ID',
    name VARCHAR(50) NOT NULL COMMENT '名称',
    description VARCHAR(500) COMMENT '描述',
    icon VARCHAR(100) COMMENT '图标',
    color VARCHAR(20) DEFAULT '#667eea' COMMENT '颜色',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识图谱根节点表';

-- 2. 修改大模块表，添加根节点关联
ALTER TABLE kg_big_module ADD COLUMN root_id BIGINT DEFAULT 1 COMMENT '所属根节点ID' AFTER id;
ALTER TABLE kg_big_module ADD CONSTRAINT fk_big_module_root FOREIGN KEY (root_id) REFERENCES kg_root(id) ON DELETE CASCADE;

-- 3. 创建知识点表（第四级）
CREATE TABLE kg_knowledge_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '知识点ID',
    small_module_id BIGINT NOT NULL COMMENT '所属小模块ID',
    name VARCHAR(100) NOT NULL COMMENT '知识点名称',
    description VARCHAR(500) COMMENT '知识点描述',
    content TEXT COMMENT '详细内容(Markdown格式)',
    video_url VARCHAR(500) COMMENT '视频链接',
    video_title VARCHAR(100) COMMENT '视频标题',
    resource_url VARCHAR(500) COMMENT '相关资源链接',
    difficulty TINYINT DEFAULT 1 COMMENT '难度: 1-入门 2-基础 3-进阶 4-高级',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (small_module_id) REFERENCES kg_small_module(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';

-- 4. 修改学习进度表，支持知识点级别
ALTER TABLE study_progress ADD COLUMN knowledge_point_id BIGINT COMMENT '知识点ID' AFTER small_module_id;
ALTER TABLE study_progress ADD CONSTRAINT fk_progress_knowledge_point FOREIGN KEY (knowledge_point_id) REFERENCES kg_knowledge_point(id) ON DELETE CASCADE;
ALTER TABLE study_progress DROP INDEX uk_user_module;
ALTER TABLE study_progress ADD UNIQUE KEY uk_user_progress (user_id, small_module_id, knowledge_point_id);

-- 5. 插入根节点数据
INSERT INTO kg_root (id, name, description, icon, color) VALUES 
(1, '人工智能', '人工智能课程知识体系', 'el-icon-cpu', '#667eea');

-- 6. 更新大模块关联根节点
UPDATE kg_big_module SET root_id = 1 WHERE root_id IS NULL;

-- 7. 插入知识点示例数据（机器学习-无监督学习下的知识点）
INSERT INTO kg_knowledge_point (small_module_id, name, description, content, difficulty, order_num) VALUES 
-- 无监督学习的知识点
((SELECT id FROM kg_small_module WHERE name = '无监督学习'), 'K-means聚类', 'K-means聚类算法原理与实现', '## K-means聚类\n\nK-means是一种常用的聚类算法，通过迭代将数据划分为K个簇。\n\n### 算法步骤\n1. 随机选择K个中心点\n2. 将每个数据点分配到最近的中心\n3. 重新计算每个簇的中心\n4. 重复步骤2-3直到收敛\n\n### 代码示例\n```python\nfrom sklearn.cluster import KMeans\nkmeans = KMeans(n_clusters=3)\nkmeans.fit(X)\n```', 2, 1),

((SELECT id FROM kg_small_module WHERE name = '无监督学习'), '层次聚类', '层次聚类算法原理与应用', '## 层次聚类\n\n层次聚类通过构建聚类树来实现数据的层次化分组。\n\n### 类型\n- 凝聚型：自底向上合并\n- 分裂型：自顶向下分裂\n\n### 优点\n- 不需要预设聚类数量\n- 可以生成树状图', 2, 2),

((SELECT id FROM kg_small_module WHERE name = '无监督学习'), '主成分分析(PCA)', 'PCA降维算法原理与实现', '## 主成分分析(PCA)\n\nPCA是一种常用的降维技术，通过线性变换将数据投影到低维空间。\n\n### 核心思想\n- 找到数据方差最大的方向\n- 将数据投影到这些方向上\n\n### 应用场景\n- 数据可视化\n- 特征压缩\n- 噪声消除\n\n```python\nfrom sklearn.decomposition import PCA\npca = PCA(n_components=2)\nX_reduced = pca.fit_transform(X)\n```', 3, 3),

((SELECT id FROM kg_small_module WHERE name = '无监督学习'), '关联规则', '关联规则挖掘算法', '## 关联规则\n\n关联规则用于发现数据项之间的关联关系。\n\n### 重要概念\n- 支持度(Support)\n- 置信度(Confidence)\n- 提升度(Lift)\n\n### 经典算法\n- Apriori算法\n- FP-Growth算法', 2, 4),

-- 监督学习的知识点
((SELECT id FROM kg_small_module WHERE name = '监督学习'), '线性回归', '线性回归算法原理', '## 线性回归\n\n线性回归是最基础的回归算法，用于预测连续值。\n\n### 公式\ny = wx + b\n\n### 损失函数\n均方误差(MSE)', 1, 1),

((SELECT id FROM kg_small_module WHERE name = '监督学习'), '逻辑回归', '逻辑回归分类算法', '## 逻辑回归\n\n逻辑回归用于二分类问题。\n\n### Sigmoid函数\nσ(z) = 1/(1+e^(-z))', 1, 2),

((SELECT id FROM kg_small_module WHERE name = '监督学习'), '决策树', '决策树算法原理', '## 决策树\n\n决策树通过树形结构进行决策。\n\n### 划分标准\n- 信息增益\n- 基尼系数', 2, 3),

((SELECT id FROM kg_small_module WHERE name = '监督学习'), '支持向量机', 'SVM算法原理', '## 支持向量机\n\nSVM寻找最优超平面进行分类。\n\n### 核函数\n- 线性核\n- 多项式核\n- RBF核', 3, 4),

-- 强化学习的知识点
((SELECT id FROM kg_small_module WHERE name = '强化学习'), 'Q-Learning', 'Q学习算法', '## Q-Learning\n\nQ-Learning是一种值函数近似方法。\n\n### Q值更新\nQ(s,a) ← Q(s,a) + α[r + γmax Q(s\',a\') - Q(s,a)]', 3, 1),

((SELECT id FROM kg_small_module WHERE name = '强化学习'), '策略梯度', '策略梯度方法', '## 策略梯度\n\n直接优化策略函数。', 4, 2),

-- 模型评估的知识点
((SELECT id FROM kg_small_module WHERE name = '模型评估'), '准确率与精确率', '分类评估指标', '## 准确率与精确率\n\n### 准确率\n正确预测的比例\n\n### 精确率\n预测为正例中实际为正例的比例', 1, 1),

((SELECT id FROM kg_small_module WHERE name = '模型评估'), '召回率与F1分数', '分类评估指标', '## 召回率与F1分数\n\n### 召回率\n实际为正例中被正确预测的比例\n\n### F1分数\n精确率和召回率的调和平均', 1, 2),

((SELECT id FROM kg_small_module WHERE name = '模型评估'), 'ROC与AUC', '模型评估曲线', '## ROC与AUC\n\n### ROC曲线\n真阳性率vs假阳性率\n\n### AUC\nROC曲线下面积', 2, 3),

((SELECT id FROM kg_small_module WHERE name = '模型评估'), '交叉验证', '模型验证方法', '## 交叉验证\n\n### K折交叉验证\n将数据分为K份，轮流作为验证集。', 2, 4);

-- 8. 创建视图：完整知识图谱层级视图
CREATE OR REPLACE VIEW v_knowledge_graph AS
SELECT 
    r.id as root_id, r.name as root_name, r.color as root_color,
    bm.id as big_module_id, bm.name as big_module_name, bm.color as big_module_color,
    sm.id as small_module_id, sm.name as small_module_name,
    kp.id as knowledge_point_id, kp.name as knowledge_point_name, kp.difficulty
FROM kg_root r
LEFT JOIN kg_big_module bm ON bm.root_id = r.id
LEFT JOIN kg_small_module sm ON sm.big_module_id = bm.id
LEFT JOIN kg_knowledge_point kp ON kp.small_module_id = sm.id
WHERE r.status = 1 AND (bm.status IS NULL OR bm.status = 1) 
  AND (sm.status IS NULL OR sm.status = 1) 
  AND (kp.status IS NULL OR kp.status = 1);
