# -*- coding: utf-8 -*-
import codecs

intro = """## 什么是机器学习

机器学习（Machine Learning）是人工智能（AI）的一个分支，它使计算机系统能够利用数据和算法自动学习和改进其性能。

### 机器学习与传统编程的区别

| 传统编程 | 机器学习 |
|----------|----------|
| 程序员编写明确的规则 | 计算机从数据中学习规则 |
| 适用于问题明确、规则清晰的情况 | 适用于复杂、规则难以明确的情况 |
| 例子：编写计算器程序 | 例子：识别垃圾邮件的程序 |

### 机器学习的三大要素

1. **数据**：机器学习的燃料，质量越高、数量越多的数据，通常能让模型学得越好
   - 训练数据：用来教模型的数据
   - 测试数据：用来检验模型学习效果的数据
   - 真实数据：模型在实际应用中遇到的新数据

2. **算法**：机器学习的学习方法，不同的算法适用于不同类型的问题
   - 监督学习：有标准答案的学习
   - 无监督学习：没有标准答案，自己找规律
   - 强化学习：通过试错和奖励来学习

3. **模型**：学习的结果，就像学生学到的知识一样
   - 训练过程：算法从数据中学习规律
   - 推理过程：使用学到的规律做预测

### 应用领域

机器学习已经广泛应用于推荐系统、图像识别、语音识别、金融分析、自动驾驶等众多领域。
"""

evaluation = """### 学习难度

**难度**：入门级

### 评价

菜鸟教程的机器学习教程是一份非常适合初学者的中文入门教程，内容通俗易懂，配有完整的代码示例。

### 学习建议

1. **适合人群**：零基础学习者，对AI和编程感兴趣的任何人
2. **前置知识**：建议了解基本的Python编程知识
3. **学习路线**：建议按照教程顺序学习，从基础概念到实践代码
4. **实践项目**：学完基础后，推荐尝试Kaggle入门比赛如Titanic生存预测
"""

# Escape single quotes for SQL
intro_escaped = intro.replace("'", "''")
evaluation_escaped = evaluation.replace("'", "''")

sql1 = "UPDATE kg_knowledge_point SET introduction='{}' WHERE id=7;\n".format(intro_escaped)
sql2 = "UPDATE kg_knowledge_point SET evaluation='{}' WHERE id=7;\n".format(evaluation_escaped)

with codecs.open(r'd:\aicourse1\database\update_cn1_final.sql', 'w', encoding='utf-8') as f:
    f.write(sql1)

with codecs.open(r'd:\aicourse1\database\update_cn2_final.sql', 'w', encoding='utf-8') as f:
    f.write(sql2)

print("SQL files created successfully")
