-- 用户贡献的学习资源表
CREATE TABLE IF NOT EXISTS kg_resource_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    knowledge_point_id BIGINT NOT NULL COMMENT '知识点ID',
    user_id BIGINT COMMENT '提交用户ID',
    user_name VARCHAR(50) COMMENT '提交用户名',
    title VARCHAR(200) NOT NULL COMMENT '资源标题',
    url VARCHAR(500) COMMENT '资源链接',
    description TEXT COMMENT '资源描述',
    content TEXT COMMENT '资源内容（Markdown格式）',
    reason TEXT COMMENT '提交理由',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已采纳，2-已拒绝',
    reviewer_id BIGINT COMMENT '审核人ID',
    reviewer_name VARCHAR(50) COMMENT '审核人姓名',
    review_comment TEXT COMMENT '审核意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_knowledge_point_id (knowledge_point_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) COMMENT='知识点学习资源提交表';
