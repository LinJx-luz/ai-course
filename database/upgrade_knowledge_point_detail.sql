ALTER TABLE kg_knowledge_point 
ADD COLUMN code_example TEXT COMMENT '代码示例' AFTER resource_url,
ADD COLUMN estimated_time INT DEFAULT 30 COMMENT '预计学习时长(分钟)' AFTER difficulty;

UPDATE kg_knowledge_point SET 
    content = '# K-means聚类算法

## 1. 算法简介

K-means是一种经典的无监督学习算法，用于将数据分成K个不同的簇。

## 2. 算法原理

### 2.1 基本思想
- 通过迭代方式将数据划分为K个簇
- 每个簇由其中心点(质心)表示
- 目标是最小化簇内距离平方和

### 2.2 算法步骤
1. 随机选择K个初始质心
2. 将每个数据点分配到最近的质心
3. 重新计算每个簇的质心
4. 重复步骤2-3直到收敛

## 3. 优缺点

### 优点
- 算法简单易实现
- 计算效率高
- 适用于大规模数据集

### 缺点
- 需要预先指定K值
- 对初始质心敏感
- 只适用于凸形簇

## 4. 应用场景
- 客户细分
- 图像压缩
- 异常检测
- 文档聚类',
    code_example = 'import numpy as np
from sklearn.cluster import KMeans
import matplotlib.pyplot as plt

# 生成示例数据
np.random.seed(42)
X = np.random.randn(300, 2)
X[:100] += 2
X[100:200] -= 2

# 创建K-means模型
kmeans = KMeans(n_clusters=3, random_state=42)
kmeans.fit(X)

# 获取聚类结果
labels = kmeans.labels_
centers = kmeans.cluster_centers_

# 可视化结果
plt.scatter(X[:, 0], X[:, 1], c=labels, cmap="viridis")
plt.scatter(centers[:, 0], centers[:, 1], c="red", marker="x", s=200)
plt.title("K-means Clustering")
plt.show()

print(f"聚类中心: {centers}")
print(f"惯性(簇内平方和): {kmeans.inertia_:.2f}")',
    estimated_time = 45,
    difficulty = 2
WHERE name = 'K-means聚类';

UPDATE kg_knowledge_point SET 
    content = '# 层次聚类算法

## 1. 算法简介

层次聚类是一种构建聚类层次结构的算法，可以生成树状图(Dendrogram)来展示聚类过程。

## 2. 算法类型

### 2.1 凝聚层次聚类(自底向上)
1. 每个数据点初始为一个簇
2. 合并最相似的两个簇
3. 重复直到只剩一个簇

### 2.2 分裂层次聚类(自顶向下)
1. 所有数据点初始为一个簇
2. 分裂最不相似的簇
3. 重复直到每个点为一个簇

## 3. 距离度量方法
- 单链接: 最小距离
- 全链接: 最大距离
- 平均链接: 平均距离
- Ward方法: 最小方差增量

## 4. 优缺点

### 优点
- 不需要预设K值
- 可以生成层次结构
- 结果易于解释

### 缺点
- 计算复杂度高
- 一旦合并/分裂无法撤销',
    code_example = 'import numpy as np
from sklearn.cluster import AgglomerativeClustering
from scipy.cluster.hierarchy import dendrogram, linkage
import matplotlib.pyplot as plt

# 生成示例数据
np.random.seed(42)
X = np.random.randn(30, 2)

# 凝聚层次聚类
cluster = AgglomerativeClustering(n_clusters=3, linkage="ward")
labels = cluster.fit_predict(X)

# 绘制聚类结果
plt.figure(figsize=(12, 5))

plt.subplot(1, 2, 1)
plt.scatter(X[:, 0], X[:, 1], c=labels, cmap="viridis")
plt.title("Hierarchical Clustering Result")

# 绘制树状图
plt.subplot(1, 2, 2)
Z = linkage(X, method="ward")
dendrogram(Z)
plt.title("Dendrogram")

plt.tight_layout()
plt.show()',
    estimated_time = 40,
    difficulty = 2
WHERE name = '层次聚类';

UPDATE kg_knowledge_point SET 
    content = '# 主成分分析(PCA)

## 1. 算法简介

主成分分析(Principal Component Analysis)是一种常用的降维技术，通过线性变换将高维数据投影到低维空间。

## 2. 核心思想
- 找到数据方差最大的方向(主成分)
- 保留数据的主要信息
- 去除噪声和冗余

## 3. 算法步骤
1. 数据标准化
2. 计算协方差矩阵
3. 计算特征值和特征向量
4. 选择主成分
5. 数据投影

## 4. 应用场景
- 数据可视化
- 特征提取
- 噪声过滤
- 数据压缩',
    code_example = 'import numpy as np
from sklearn.decomposition import PCA
from sklearn.preprocessing import StandardScaler
import matplotlib.pyplot as plt

# 生成高维数据
np.random.seed(42)
X = np.random.randn(200, 10)

# 标准化数据
scaler = StandardScaler()
X_scaled = scaler.fit_transform(X)

# PCA降维
pca = PCA(n_components=2)
X_pca = pca.fit_transform(X_scaled)

# 可视化
plt.figure(figsize=(10, 4))

plt.subplot(1, 2, 1)
plt.scatter(X_pca[:, 0], X_pca[:, 1], alpha=0.6)
plt.xlabel("PC1")
plt.ylabel("PC2")
plt.title("PCA Result (2D)")

# 方差解释比例
plt.subplot(1, 2, 2)
explained_var = pca.explained_variance_ratio_
plt.bar(["PC1", "PC2"], explained_var)
plt.ylabel("Explained Variance Ratio")
plt.title("Variance Explained")

plt.tight_layout()
plt.show()

print(f"方差解释比例: {explained_var}")
print(f"累计方差解释: {sum(explained_var):.2%}")',
    estimated_time = 50,
    difficulty = 3
WHERE name = '主成分分析(PCA)';
