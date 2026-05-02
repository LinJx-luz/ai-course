-- 插入评测分类数据（使用现有的表结构）
INSERT INTO assessment_category (name, code, description, icon, color, sort_order) VALUES
(_utf8mb4 'Python基础', 'python_basic', _utf8mb4 'Python语言基础语法能力', 'el-icon-edit', '#409EFF', 1),
(_utf8mb4 '数据结构', 'data_structure', _utf8mb4 '数据结构与算法基础', 'el-icon-s-data', '#67C23A', 2),
(_utf8mb4 '机器学习', 'machine_learning', _utf8mb4 '机器学习理论理解', 'el-icon-s-marketing', '#E6A23C', 3),
(_utf8mb4 '深度学习', 'deep_learning', _utf8mb4 '深度学习框架应用', 'el-icon-s-grid', '#F56C6C', 4),
(_utf8mb4 'AI大模型', 'ai_llm', _utf8mb4 '大语言模型应用能力', 'el-icon-cpu', '#909399', 5),
(_utf8mb4 '项目实践', 'project_practice', _utf8mb4 '实际项目开发能力', 'el-icon-s-platform', '#b37feb', 6);