ALTER TABLE kg_knowledge_point ADD COLUMN code_example TEXT COMMENT '代码示例' AFTER resource_url;

ALTER TABLE kg_knowledge_point ADD COLUMN video_title VARCHAR(255) COMMENT '视频标题' AFTER video_url;

ALTER TABLE kg_knowledge_point ADD COLUMN estimated_time INT DEFAULT 30 COMMENT '预计学习时长(分钟)' AFTER difficulty;
