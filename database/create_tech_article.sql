CREATE TABLE IF NOT EXISTS tech_article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT '标题',
    summary TEXT COMMENT '摘要',
    content LONGTEXT COMMENT '内容',
    cover_url VARCHAR(500) COMMENT '封面图URL',
    category VARCHAR(50) COMMENT '分类：AI技术、AI应用、AI研究、行业动态等',
    tags VARCHAR(255) COMMENT '标签',
    source VARCHAR(255) COMMENT '来源',
    source_url VARCHAR(500) COMMENT '原文链接',
    author VARCHAR(100) COMMENT '作者',
    user_id BIGINT COMMENT '发布用户ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已发布，2-已拒绝，3-已下架',
    is_original TINYINT DEFAULT 0 COMMENT '是否原创：0-转载，1-原创',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    reward_points INT DEFAULT 0 COMMENT '奖励积分',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    publish_time DATETIME COMMENT '发布时间',
    KEY idx_status (status),
    KEY idx_category (category),
    KEY idx_user (user_id),
    KEY idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='前沿技术文章表';

CREATE TABLE IF NOT EXISTS tech_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-删除，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_article (article_id),
    KEY idx_user (user_id),
    KEY idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技术文章评论表';

CREATE TABLE IF NOT EXISTS tech_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_article_user (article_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章点赞记录表';

INSERT INTO tech_article (title, summary, content, category, tags, source, author, status, is_original, is_top, reward_points, publish_time) VALUES
('GPT-4o发布：多模态AI的新突破', 'OpenAI发布GPT-4o，实现文本、图像、音频的统一处理，响应速度大幅提升。', 'OpenAI发布了最新的GPT-4o模型，这是一个具有革命性意义的多模态AI模型。\n\n## 主要特点\n\n1. **多模态统一处理**：GPT-4o可以同时处理文本、图像和音频输入，无需多个模型协作。\n\n2. **响应速度提升**：相比GPT-4，响应速度提升了2-3倍，接近人类对话的节奏。\n\n3. **成本降低**：API调用成本降低了50%，使得更多开发者可以使用。\n\n## 应用前景\n\nGPT-4o的发布将推动AI在客服、教育、医疗等领域的应用，特别是需要实时交互的场景。', 'AI技术', 'GPT,OpenAI,多模态', 'OpenAI官网', 'AI编辑部', 1, 0, 1, 10, NOW()),

('Claude 3.5 Sonnet：Anthropic的新一代AI助手', 'Anthropic发布Claude 3.5 Sonnet，在推理能力和代码生成方面表现优异。', 'Anthropic发布了Claude 3.5 Sonnet，这是Claude系列中最先进的模型。\n\n## 性能对比\n\n在多项基准测试中，Claude 3.5 Sonnet表现出色：\n- 代码生成：超过GPT-4\n- 数学推理：接近人类专家水平\n- 长文本理解：支持200K上下文\n\n## 安全特性\n\nClaude 3.5 Sonnet继承了Anthropic一贯的安全理念，具有更强的拒绝有害请求的能力。', 'AI技术', 'Claude,Anthropic,大模型', 'Anthropic官网', 'AI编辑部', 1, 0, 0, 10, NOW()),

('Sora：OpenAI的视频生成革命', 'OpenAI发布Sora视频生成模型，可以根据文本生成长达60秒的高质量视频。', 'OpenAI发布了Sora，这是一个革命性的文本到视频生成模型。\n\n## 技术特点\n\n1. **长视频生成**：可以生成长达60秒的视频，远超现有模型。\n\n2. **高分辨率**：支持1080p分辨率输出。\n\n3. **物理一致性**：生成的视频具有较好的物理一致性。\n\n## 应用场景\n\n- 影视制作\n- 广告创意\n- 教育培训\n- 游戏开发', 'AI应用', 'Sora,OpenAI,视频生成,AIGC', 'OpenAI官网', 'AI编辑部', 1, 0, 0, 10, NOW()),

('AI Agent：人工智能的下一个前沿', 'AI Agent成为2024年最热门的AI研究方向，各大公司纷纷布局。', 'AI Agent（人工智能代理）正在成为AI领域的下一个重大突破。\n\n## 什么是AI Agent\n\nAI Agent是指能够自主感知环境、做出决策并执行行动的AI系统。\n\n## 主要进展\n\n1. **AutoGPT**：自主任务规划和执行\n2. **AgentGPT**：浏览器中运行的AI代理\n3. **BabyAGI**：任务驱动的自主代理\n\n## 挑战与机遇\n\n- 长期记忆和规划能力\n- 工具使用和API调用\n- 安全性和可控性', 'AI研究', 'AI Agent,AutoGPT,自主AI', 'AI科技评论', 'AI编辑部', 1, 0, 0, 10, NOW()),

('RAG技术：让大模型拥有实时知识', 'RAG（检索增强生成）技术成为解决大模型知识更新问题的主流方案。', 'RAG（Retrieval-Augmented Generation）技术正在改变大模型的应用方式。\n\n## RAG原理\n\nRAG结合了信息检索和文本生成：\n1. 用户提问时，先从知识库检索相关文档\n2. 将检索结果作为上下文输入大模型\n3. 大模型基于上下文生成回答\n\n## 技术栈\n\n- 向量数据库：Pinecone、Milvus、Chroma\n- Embedding模型：OpenAI、BGE\n- 框架：LangChain、LlamaIndex\n\n## 应用场景\n\n- 企业知识库问答\n- 智能客服\n- 文档分析', 'AI技术', 'RAG,向量数据库,LangChain', '机器之心', 'AI编辑部', 1, 0, 0, 10, NOW());
