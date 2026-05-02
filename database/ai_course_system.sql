-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_course_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ai_course_system;

-- 用户表
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色: 0-学生 1-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 知识图谱大模块表
CREATE TABLE kg_big_module (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '大模块ID',
    name VARCHAR(50) NOT NULL COMMENT '模块名称',
    description VARCHAR(500) COMMENT '模块描述',
    icon VARCHAR(100) COMMENT '图标',
    color VARCHAR(20) COMMENT '节点颜色',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识图谱大模块表';

-- 知识图谱小模块表
CREATE TABLE kg_small_module (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '小模块ID',
    big_module_id BIGINT NOT NULL COMMENT '所属大模块ID',
    name VARCHAR(50) NOT NULL COMMENT '模块名称',
    description VARCHAR(500) COMMENT '模块描述',
    content TEXT COMMENT '详细内容(Markdown格式)',
    video_url VARCHAR(500) COMMENT '教学视频URL',
    video_title VARCHAR(100) COMMENT '视频标题',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (big_module_id) REFERENCES kg_big_module(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识图谱小模块表';

-- 学习进度表
CREATE TABLE study_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '进度ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    small_module_id BIGINT NOT NULL COMMENT '小模块ID',
    status TINYINT DEFAULT 0 COMMENT '学习状态: 0-未学 1-学习中 2-已学',
    study_time INT DEFAULT 0 COMMENT '学习时长(分钟)',
    last_visit_time DATETIME COMMENT '最后访问时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_module (user_id, small_module_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (small_module_id) REFERENCES kg_small_module(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习进度表';

-- 资源分类表
CREATE TABLE resource_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源分类表';

-- 资源表
CREATE TABLE resource (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '资源ID',
    category_id BIGINT COMMENT '分类ID',
    title VARCHAR(100) NOT NULL COMMENT '资源标题',
    description VARCHAR(500) COMMENT '资源描述',
    file_name VARCHAR(255) COMMENT '原始文件名',
    file_path VARCHAR(500) COMMENT '文件存储路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES resource_category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

-- 公告表
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(100) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    cover_image VARCHAR(255) COMMENT '封面图片',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否 1-是',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-草稿 1-发布',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 测验表
CREATE TABLE quiz (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '测验ID',
    title VARCHAR(100) NOT NULL COMMENT '测验标题',
    description VARCHAR(500) COMMENT '测验描述',
    small_module_id BIGINT COMMENT '关联小模块ID',
    total_score INT DEFAULT 100 COMMENT '总分',
    duration INT DEFAULT 60 COMMENT '时长(分钟)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (small_module_id) REFERENCES kg_small_module(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测验表';

-- 测验题目表
CREATE TABLE quiz_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    quiz_id BIGINT NOT NULL COMMENT '测验ID',
    question_type TINYINT NOT NULL COMMENT '题目类型: 1-单选 2-多选 3-判断',
    question_text TEXT NOT NULL COMMENT '题目内容',
    options TEXT COMMENT '选项(JSON格式: [{"key":"A","value":"选项内容"},...])',
    answer VARCHAR(50) NOT NULL COMMENT '正确答案',
    score INT DEFAULT 0 COMMENT '分值',
    explanation TEXT COMMENT '答案解析',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (quiz_id) REFERENCES quiz(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测验题目表';

-- 测验记录表
CREATE TABLE quiz_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    quiz_id BIGINT NOT NULL COMMENT '测验ID',
    score INT DEFAULT 0 COMMENT '得分',
    total_score INT DEFAULT 0 COMMENT '总分',
    correct_count INT DEFAULT 0 COMMENT '正确题数',
    total_count INT DEFAULT 0 COMMENT '总题数',
    duration INT DEFAULT 0 COMMENT '用时(秒)',
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quiz(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测验记录表';

-- 测验答题详情表
CREATE TABLE quiz_answer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '答题ID',
    record_id BIGINT NOT NULL COMMENT '测验记录ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    user_answer VARCHAR(50) COMMENT '用户答案',
    is_correct TINYINT DEFAULT 0 COMMENT '是否正确: 0-错误 1-正确',
    FOREIGN KEY (record_id) REFERENCES quiz_record(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES quiz_question(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测验答题详情表';

-- 错题记录表
CREATE TABLE wrong_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '错题ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    wrong_count INT DEFAULT 1 COMMENT '错误次数',
    last_wrong_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最近错误时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_question (user_id, question_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES quiz_question(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题记录表';

-- 讨论区帖子表
CREATE TABLE discussion_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    small_module_id BIGINT COMMENT '关联小模块ID',
    title VARCHAR(100) NOT NULL COMMENT '帖子标题',
    content TEXT COMMENT '帖子内容',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    reply_count INT DEFAULT 0 COMMENT '回复次数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (small_module_id) REFERENCES kg_small_module(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论区帖子表';

-- 讨论区回复表
CREATE TABLE discussion_reply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '回复ID',
    post_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT COMMENT '父回复ID(用于楼中楼)',
    content TEXT COMMENT '回复内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (post_id) REFERENCES discussion_post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES discussion_reply(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论区回复表';

-- 代码保存记录表
CREATE TABLE code_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(100) COMMENT '代码标题',
    code TEXT NOT NULL COMMENT '代码内容',
    language VARCHAR(20) NOT NULL COMMENT '编程语言',
    description VARCHAR(500) COMMENT '代码描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码保存记录表';

-- AI聊天记录表
CREATE TABLE chat_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    session_id VARCHAR(50) COMMENT '会话ID',
    role VARCHAR(20) NOT NULL COMMENT '角色: user/assistant',
    content TEXT NOT NULL COMMENT '消息内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI聊天记录表';

-- 插入初始管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO user (username, password, email, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@example.com', 1, 1);

-- 插入知识图谱大模块初始数据
INSERT INTO kg_big_module (name, description, icon, color, order_num) VALUES 
('人工智能概论', '人工智能的基本概念、发展历史和应用领域', 'el-icon-cpu', '#409EFF', 1),
('知识表示与知识图谱', '知识表示方法和知识图谱构建技术', 'el-icon-connection', '#67C23A', 2),
('机器学习', '机器学习的基本原理和常用算法', 'el-icon-data-analysis', '#E6A23C', 3),
('深度学习基础', '神经网络和深度学习的核心概念', 'el-icon-cpu', '#F56C6C', 4),
('大语言模型', '大语言模型的原理和应用', 'el-icon-chat-dot-round', '#909399', 5);

-- 插入知识图谱小模块初始数据(以机器学习为例)
INSERT INTO kg_small_module (big_module_id, name, description, content, order_num) VALUES 
(3, '监督学习', '监督学习的基本概念和常用算法', '## 监督学习\n\n监督学习是机器学习中最常见的类型，它使用带有标签的训练数据来学习映射函数。\n\n### 主要算法\n- 线性回归\n- 逻辑回归\n- 决策树\n- 支持向量机\n- 神经网络', 1),
(3, '无监督学习', '无监督学习的基本概念和常用算法', '## 无监督学习\n\n无监督学习使用没有标签的数据来发现数据中的模式和结构。\n\n### 主要算法\n- K-means聚类\n- 层次聚类\n- 主成分分析(PCA)\n- 关联规则', 2),
(3, '强化学习', '强化学习的基本概念和常用算法', '## 强化学习\n\n强化学习是一种通过与环境交互来学习最优策略的机器学习方法。\n\n### 核心概念\n- 智能体(Agent)\n- 环境(Environment)\n- 奖励(Reward)\n- 状态(State)\n- 动作(Action)', 3),
(3, '模型评估', '机器学习模型的评估方法和指标', '## 模型评估\n\n模型评估是机器学习中非常重要的一环，用于评估模型的性能。\n\n### 评估指标\n- 准确率(Accuracy)\n- 精确率(Precision)\n- 召回率(Recall)\n- F1分数\n- AUC-ROC', 4);

-- 插入资源分类
INSERT INTO resource_category (name, description, order_num) VALUES 
('PPT课件', '课程PPT课件资源', 1),
('PDF文档', 'PDF格式文档资源', 2),
('数据集', '实验数据集', 3),
('代码示例', '课程相关代码示例', 4),
('其他资源', '其他学习资源', 5);

-- 插入示例公告
INSERT INTO announcement (title, content, is_top, status, publish_time) VALUES 
('欢迎学习《人工智能基础》课程', '欢迎各位同学选修《人工智能基础》课程！本课程将带领大家深入了解人工智能的基本概念、核心技术和应用领域。\n\n## 课程特色\n- AI知识图谱导航学习\n- 在线代码运行实践\n- AI智能助教答疑\n\n祝大家学习愉快！', 1, 1, NOW());
