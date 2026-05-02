UPDATE kg_knowledge_point SET content = '## 线性回归

### 数学表示
给定输入特征 X = (x1, x2, ..., xn)，预测输出 y：
```
y = w x + b
```

其中：
- **w**：权重向量（斜率）
- **b**：偏置（截距）

### 损失函数
使用均方误差(MSE)：
```
L(w, b) = (1/m) * Σ(yi - (w*xi + b))²
```

### 求解方法
1. **正规方程**：直接求解最优解
2. **梯度下降**：迭代优化

### sklearn实现
```python
from sklearn.linear_model import LinearRegression

model = LinearRegression()
model.fit(X_train, y_train)
y_pred = model.predict(X_test)
```

### 应用场景
- 房价预测
- 销售趋势分析
- 风险评估
- 趋势预测
' WHERE name = '线性回归';

UPDATE kg_knowledge_point SET content = '## 逻辑回归

### Sigmoid函数
将线性输出映射到(0, 1)区间，表示概率。
```
σ(z) = 1 / (1 + e^(-z))
```

### 数学模型
```
P(y=1|x) = σ(w*x + b)
```

### 决策边界
```
P(y=1|x) > 0.5 → w*x + b > 0
```

### 损失函数
二元交叉熵损失：
```
L(y, p) = -[y*log(p) + (1-y)*log(1-p)]
```

### sklearn实现
```python
from sklearn.linear_model import LogisticRegression

model = LogisticRegression()
model.fit(X_train, y_train)
y_pred = model.predict(X_test)
```

### 应用场景
- 垃圾邮件分类
- 疾病诊断
- 信用评估
- 流失预测
' WHERE name = '逻辑回归';

UPDATE kg_knowledge_point SET content = '## K-means聚类

### 算法步骤

1. **初始化**：随机选择K个中心点（质心）

2. **分配**：将每个数据点分配到最近的质心
```
c = arg min ||x - μ||
```

3. **更新**：重新计算每个簇的质心
```
μj = (1/|Cj|) * Σ x
```

4. **迭代**：重复步骤2-3直到收敛

### 目标函数
最小化簇内平方误差：
```
J = Σ ||x - μj||²
```

### sklearn实现
```python
from sklearn.cluster import KMeans

kmeans = KMeans(n_clusters=3, random_state=42)
labels = kmeans.fit_predict(X)
centers = kmeans.cluster_centers_
```

### 选择K值
1. **肘部法则(Elbow Method)**
2. **轮廓系数(Silhouette Score)**
' WHERE name = 'k-means算法';

UPDATE kg_knowledge_point SET content = '## 主成分分析(PCA)

### 核心思想
找到数据中方差最大的方向（主成分），将数据投影到这些方向上。

### 数学步骤

#### 1. 中心化
```
X_centered = X - mean(X)
```

#### 2. 计算协方差矩阵
```
Σ = (1/(n-1)) * X^T * X
```

#### 3. 特征值分解
```
Σ v = λ v
```

#### 4. 选择主成分
选择前K个最大的特征值对应的特征向量

### sklearn实现
```python
from sklearn.decomposition import PCA

pca = PCA(n_components=2)
X_reduced = pca.fit_transform(X)
print(pca.explained_variance_ratio_)
```

### 应用场景
- 数据可视化
- 特征压缩
- 噪声去除
- 预处理步骤
' WHERE name = '主成分分析(PCA)';

UPDATE kg_knowledge_point SET content = '## 决策树

### 概念
决策树是一种用于分类和回归的监督学习算法，通过树形结构进行决策。

### 划分标准

#### 信息增益
衡量熵的减少量
```
Gain(S, A) = H(S) - H(S|A)
```

#### 基尼系数
衡量数据的不纯度
```
Gini(S) = 1 - Σ pi²
```

### 常用算法
- **ID3**：使用信息增益
- **C4.5**：使用信息增益率
- **CART**：使用基尼系数

### 剪枝方法
1. **预剪枝**：提前停止树的生长
2. **后剪枝**：生成完整树后剪枝

### sklearn实现
```python
from sklearn.tree import DecisionTreeClassifier

clf = DecisionTreeClassifier(max_depth=5)
clf.fit(X_train, y_train)
```
' WHERE name = '决策树';

UPDATE kg_knowledge_point SET content = '## 支持向量机(SVM)

### 概念
支持向量机SVM是一种强大的分类算法，通过寻找最优超平面进行分类。

### 核函数
使SVM能够处理非线性问题：

| 核函数 | 公式 | 特点 |
|--------|------|------|
| 线性核 | K(x, y) = x*y | 简单高效 |
| 多项式核 | K(x, y) = (ax*y + b)^d | 灵活维度 |
| RBF核 | K(x, y) = exp(-||x-y||²/2σ²) | 应用最广 |

### 软间隔
允许一定程度的分类错误，增强模型的鲁棒性。

### sklearn实现
```python
from sklearn.svm import SVC

clf = SVC(kernel=''rbf'', C=1.0)
clf.fit(X_train, y_train)
```

### 适用场景
- 小样本、高维数据
- 图像分类
- 文本分类
' WHERE name = '支持向量机';

UPDATE kg_knowledge_point SET content = '## 马尔可夫决策过程(MDP)

### 核心要素
- **状态集合 S**：所有可能的状态
- **动作集合 A**：所有可能的动作
- **转移概率 P**：状态转移的概率
- **奖励函数 R**：采取动作后的奖励
- **折扣因子 γ**：未来奖励的重要性

### 策略
策略π定义了在每个状态下选择动作的方式：
```
π(a|s) = P(at = a | st = s)
```

### 目标
最优化累计折扣奖励的期望：
```
G = Σ γ^t * Rt
```

### 马尔可夫性质
未来只与当前状态有关，与过去无关。
' WHERE name = '马尔可夫决策过程';

UPDATE kg_knowledge_point SET content = '## 深度Q网络(DQN)

### 核心思想
将深度学习与Q-Learning结合，使用神经网络近似Q值函数。

### 关键技术

#### 1. 经验回放(Experience Replay)
存储经验到回放缓冲区，随机采样，打破数据相关性。

#### 2. 目标网络(Target Network)
定期更新目标网络的参数，提高收敛性。

### 算法步骤
1. 初始化Q网络和目标网络
2. 将经验存入回放缓冲区
3. 从缓冲区随机采样
4. 计算TD目标并更新Q网络
5. 定期更新目标网络

### 应用
- Atari游戏
- 机器人控制
- 自动驾驶
' WHERE name = '深度Q网络DQN';

UPDATE kg_knowledge_point SET content = '## 混淆矩阵

### 基本概念
混淆矩阵是分类结果的可视化表格：

|  | 预测正例 | 预测负例 |
|--|----------|----------|
| **实际正例** | TP | FN |
| **实际负例** | FP | TN |

### 指标计算

#### 准确率
```
Accuracy = (TP + TN) / Total
```

#### 精确率
```
Precision = TP / (TP + FP)
```

#### 召回率
```
Recall = TP / (TP + FN)
```

#### F1分数
```
F1 = 2 * Precision * Recall / (Precision + Recall)
```

### 适用场景
对于不平衡数据集，混淆矩阵特别有用。
' WHERE name = '混淆矩阵';

UPDATE kg_knowledge_point SET content = '## 交叉验证

### K折交叉验证
将数据分为K份，轮流使用其中一份作为验证集：

```
[1] [2] [3] [4] [5]
 T  T  T  T  V   ← 第1折
 T  T  T  V  T   ← 第2折
 T  T  V  T  T   ← 第3折
 T  V  T  T  T   ← 第4折
 V  T  T  T  T   ← 第5折
```

### 留一交叉验证
K等于样本数的特殊情况，每次只留一个样本作为验证。

### 优点
1. 充分利用有限数据
2. 减小评估偏差
3. 提高模型稳定性

### sklearn实现
```python
from sklearn.model_selection import cross_val_score

scores = cross_val_score(model, X, y, cv=5)
```
' WHERE name = '交叉验证';
