CREATE TABLE IF NOT EXISTS wechat_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '公众号名称',
    description TEXT COMMENT '公众号简介',
    qr_code_url VARCHAR(500) COMMENT '二维码图片URL',
    account_id VARCHAR(100) COMMENT '公众号ID/微信号',
    category VARCHAR(50) COMMENT '分类：AI技术、AI应用、AI资讯等',
    tags VARCHAR(255) COMMENT '标签',
    recommend_reason TEXT COMMENT '推荐理由',
    article_count INT DEFAULT 0 COMMENT '文章数量',
    follower_count INT DEFAULT 0 COMMENT '粉丝数',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-待审核，1-已发布，2-已下架',
    is_official TINYINT DEFAULT 0 COMMENT '是否官方推荐：0-用户分享，1-官方推荐',
    user_id BIGINT COMMENT '分享用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_status (status),
    KEY idx_category (category),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信公众号推荐表';

CREATE TABLE IF NOT EXISTS wechat_article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL COMMENT '公众号ID',
    title VARCHAR(255) NOT NULL COMMENT '文章标题',
    summary TEXT COMMENT '文章摘要',
    cover_url VARCHAR(500) COMMENT '封面图URL',
    article_url VARCHAR(500) COMMENT '文章链接',
    author VARCHAR(100) COMMENT '作者',
    publish_date DATE COMMENT '发布日期',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_account (account_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公众号文章表';

INSERT INTO wechat_account (name, description, account_id, category, recommend_reason, is_official, status) VALUES
('机器之心', '专注人工智能前沿技术报道，深度解读AI行业动态', 'almosthuman2014', 'AI资讯', '国内领先的AI科技媒体，提供最新AI技术资讯和深度分析', 1, 1),
('新智元', '人工智能领域权威媒体，报道AI前沿技术与应用', 'AI_era', 'AI资讯', 'AI领域头部媒体，内容专业且更新及时', 1, 1),
('量子位', '追踪人工智能前沿科技，报道AI创新应用', 'QbitAI', 'AI资讯', '优质AI科技媒体，文章质量高，覆盖面广', 1, 1),
('AI科技评论', '聚焦人工智能前沿研究，解读学术论文', 'aitechtalk', 'AI技术', '专注于AI学术研究报道，适合深入学习', 1, 1),
('PaperWeekly', 'AI学术论文推荐与解读社区', 'paperweekly', 'AI技术', '论文爱好者的聚集地，每周精选优质论文', 1, 1),
('深度学习技术前沿', '深度学习、机器学习技术分享', 'deeplearning_tech', 'AI技术', '深度学习技术干货分享，适合技术进阶', 1, 1);
