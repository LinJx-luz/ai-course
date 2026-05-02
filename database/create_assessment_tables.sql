CREATE TABLE IF NOT EXISTS assessment_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '能力名称',
    code VARCHAR(50) NOT NULL COMMENT '能力代码',
    description TEXT COMMENT '能力描述',
    weight DECIMAL(5,2) DEFAULT 1.00 COMMENT '权重',
    icon VARCHAR(100) COMMENT '图标',
    color VARCHAR(20) COMMENT '颜色',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测能力类别表';

CREATE TABLE IF NOT EXISTS assessment_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL COMMENT '能力类别ID',
    name VARCHAR(100) NOT NULL COMMENT '评测项名称',
    description TEXT COMMENT '评测项描述',
    max_score INT DEFAULT 100 COMMENT '最高分',
    weight DECIMAL(5,2) DEFAULT 1.00 COMMENT '权重',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测项表';

CREATE TABLE IF NOT EXISTS assessment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    category_id BIGINT NOT NULL COMMENT '能力类别ID',
    item_id BIGINT NOT NULL COMMENT '评测项ID',
    score DECIMAL(5,2) DEFAULT 0 COMMENT '得分',
    max_score DECIMAL(5,2) DEFAULT 100 COMMENT '满分',
    source VARCHAR(50) COMMENT '得分来源: quiz/code/progress/manual',
    source_id BIGINT COMMENT '来源ID',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_user (user_id),
    KEY idx_category (category_id),
    KEY idx_user_category (user_id, category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测记录表';

CREATE TABLE IF NOT EXISTS assessment_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    category_id BIGINT NOT NULL COMMENT '能力类别ID',
    total_score DECIMAL(5,2) DEFAULT 0 COMMENT '总分',
    max_score DECIMAL(5,2) DEFAULT 100 COMMENT '满分',
    level VARCHAR(20) COMMENT '等级: A/B/C/D/E',
    rank_in_category INT COMMENT '该能力排名',
    total_users INT COMMENT '参与排名总人数',
    last_assess_time DATETIME COMMENT '最后评测时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_category (user_id, category_id),
    KEY idx_user (user_id),
    KEY idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测汇总表';

CREATE TABLE IF NOT EXISTS assessment_ranking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_score DECIMAL(5,2) DEFAULT 0 COMMENT '综合总分',
    overall_rank INT COMMENT '综合排名',
    total_users INT COMMENT '参与排名总人数',
    assess_period VARCHAR(20) COMMENT '评测周期: weekly/monthly/all',
    period_start DATE COMMENT '周期开始日期',
    period_end DATE COMMENT '周期结束日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_user (user_id),
    KEY idx_period (assess_period, period_start),
    KEY idx_rank (overall_rank)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测排名表';

INSERT INTO assessment_category (name, code, description, weight, icon, color, sort_order) VALUES
('专业知识能力', 'professional_knowledge', '对人工智能基础理论、算法原理、模型架构等专业知识的掌握程度', 1.00, 'el-icon-reading', '#409EFF', 1),
('实践应用能力', 'practical_application', '运用所学知识解决实际问题、完成项目开发的能力', 1.20, 'el-icon-s-platform', '#67C23A', 2),
('高阶创新能力', 'advanced_innovation', '独立思考、创新思维、解决复杂问题的能力', 1.50, 'el-icon-magic-stick', '#E6A23C', 3),
('综合素养能力', 'comprehensive_quality', '团队协作、沟通表达、项目管理等综合素养', 1.00, 'el-icon-user', '#F56C6C', 4),
('AI应用能力', 'ai_application', '使用AI工具解决实际问题的能力', 1.30, 'el-icon-cpu', '#909399', 5),
('AI安全与伦理', 'ai_ethics', '对AI安全风险、伦理问题的认知和应对能力', 1.10, 'el-icon-warning', '#b37feb', 6);

INSERT INTO assessment_item (category_id, name, description, max_score, weight, sort_order) VALUES
(1, '理论知识测验', '基础理论知识的测验成绩', 100, 1.00, 1),
(1, '知识图谱完成度', '知识图谱学习完成情况', 100, 0.80, 2),
(1, '概念理解', '对核心概念的理解程度', 100, 0.90, 3),
(2, '代码实践', '在线编程练习成绩', 100, 1.20, 1),
(2, '项目完成', '实践项目完成情况', 100, 1.00, 2),
(2, '问题解决', '解决实际问题的能力', 100, 1.10, 3),
(3, '创新思维', '创新方案设计能力', 100, 1.00, 1),
(3, '研究能力', '独立研究和探索能力', 100, 1.00, 2),
(3, '竞赛成绩', '学科竞赛获奖情况', 100, 1.20, 3),
(4, '团队协作', '团队合作表现', 100, 1.00, 1),
(4, '沟通表达', '表达和沟通能力', 100, 0.90, 2),
(4, '学习态度', '学习积极性和主动性', 100, 0.80, 3),
(5, 'AI工具使用', '熟练使用各类AI工具', 100, 1.00, 1),
(5, 'AI助教互动', '与AI助教的互动质量', 100, 0.80, 2),
(5, 'AI项目实践', 'AI相关项目实践经验', 100, 1.20, 3),
(6, '安全意识', 'AI安全风险认知', 100, 1.00, 1),
(6, '伦理判断', 'AI伦理问题判断能力', 100, 1.00, 2),
(6, '合规应用', '合规使用AI的能力', 100, 0.90, 3);
