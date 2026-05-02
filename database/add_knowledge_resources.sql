-- 添加中转网站相关字段
ALTER TABLE kg_knowledge_point ADD COLUMN resource_type VARCHAR(50) COMMENT '资源类型：video-视频，project-项目，document-文档，tool-工具，course-课程' AFTER content;
ALTER TABLE kg_knowledge_point ADD COLUMN external_links TEXT COMMENT '外部链接JSON：[{"title":"","url":"","description":"","icon":"","rating":5}]' AFTER resource_url;
ALTER TABLE kg_knowledge_point ADD COLUMN introduction TEXT COMMENT '中转页介绍内容' AFTER external_links;
ALTER TABLE kg_knowledge_point ADD COLUMN evaluation TEXT COMMENT '评价与建议' AFTER introduction;
