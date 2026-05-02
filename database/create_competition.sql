CREATE TABLE IF NOT EXISTS competition (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '竞赛名称',
    level VARCHAR(20) NOT NULL DEFAULT 'national' COMMENT '竞赛级别：national-国家级，provincial-省级，school-校级',
    organizer VARCHAR(200) COMMENT '主办单位',
    description TEXT COMMENT '竞赛简介',
    content TEXT COMMENT '竞赛内容详情',
    requirements TEXT COMMENT '参赛要求',
    awards TEXT COMMENT '奖项设置',
    registration_start DATETIME COMMENT '报名开始时间',
    registration_end DATETIME COMMENT '报名截止时间',
    competition_start DATETIME COMMENT '比赛开始时间',
    competition_end DATETIME COMMENT '比赛结束时间',
    status VARCHAR(20) DEFAULT 'upcoming' COMMENT '状态：upcoming-即将开始，registering-报名中，ongoing-进行中，ended-已结束',
    cover_image VARCHAR(500) COMMENT '封面图片URL',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学科竞赛表';

INSERT INTO competition (name, level, organizer, description, content, requirements, awards, registration_start, registration_end, competition_start, competition_end, status) VALUES
('全国大学生人工智能创新大赛', 'national', '教育部高等教育司', '面向全国高校大学生的综合性人工智能创新竞赛，旨在培养大学生的创新意识、团队合作精神和解决复杂工程问题的能力。', '## 竞赛内容\n\n### 赛道设置\n1. **智能识别赛道**：图像识别、语音识别、自然语言处理等\n2. **智能机器人赛道**：机器人导航、抓取、交互等\n3. **创新应用赛道**：AI技术在各领域的创新应用\n\n### 比赛形式\n- 初赛：线上提交作品和文档\n- 复赛：线上答辩\n- 决赛：现场展示和答辩\n\n### 评分标准\n- 技术创新性（30%）\n- 应用价值（25%）\n- 完成度（25%）\n- 答辩表现（20%）', '## 参赛要求\n\n1. 全日制在校本科生、研究生\n2. 每队3-5人，可跨校组队\n3. 每队需有1-2名指导教师\n4. 参赛作品须为原创，不得抄袭', '## 奖项设置\n\n- 一等奖：参赛队伍的10%\n- 二等奖：参赛队伍的20%\n- 三等奖：参赛队伍的30%\n- 优秀组织奖：若干\n- 优秀指导教师奖：若干', '2024-03-01 00:00:00', '2024-04-30 23:59:59', '2024-05-01 00:00:00', '2024-05-31 23:59:59', 'registering'),

('蓝桥杯全国软件和信息技术专业人才大赛', 'national', '工业和信息化部人才交流中心', '国内最具影响力的高校IT类赛事之一，涵盖软件设计、电子设计、单片机设计等多个赛道。', '## 竞赛内容\n\n### 赛道设置\n1. **软件设计赛道**\n   - C/C++程序设计\n   - Java软件开发\n   - Python程序设计\n   - Web应用开发\n\n2. **电子设计赛道**\n   - 单片机设计与开发\n   - 嵌入式设计与开发\n\n### 比赛形式\n- 省赛：个人赛，上机编程\n- 国赛：个人赛，上机编程\n\n### 评分标准\n- 程序正确性（60%）\n- 代码效率（20%）\n- 代码规范（20%）', '## 参赛要求\n\n1. 全日制在校大学生（本科、高职）\n2. 个人参赛，不可组队\n3. 按年级分组：A组（研究生）、B组（重点本科）、C组（普通本科）、D组（高职高专）', '## 奖项设置\n\n省赛：\n- 一等奖：参赛人数的10%\n- 二等奖：参赛人数的20%\n- 三等奖：参赛人数的30%\n\n国赛：\n- 一等奖：参赛人数的5%\n- 二等奖：参赛人数的15%\n- 三等奖：参赛人数的30%', '2024-01-01 00:00:00', '2024-03-31 23:59:59', '2024-04-01 00:00:00', '2024-06-30 23:59:59', 'ongoing'),

('中国大学生计算机设计大赛', 'national', '教育部高等学校计算机类专业教学指导委员会', '面向中国高校大学生的一项综合性计算机设计竞赛，涵盖软件应用与开发、微课与教学辅助、物联网应用等多个类别。', '## 竞赛内容\n\n### 类别设置\n1. **软件应用与开发**\n2. **微课与教学辅助**\n3. **物联网应用**\n4. **大数据**\n5. **人工智能**\n6. **信息可视化设计**\n7. **数媒静态设计**\n8. **数媒动漫与短片**\n9. **数媒游戏与交互设计**\n10. **数媒微视频**\n\n### 比赛形式\n- 校赛选拔\n- 省级赛（国赛预赛）\n- 国赛决赛', '## 参赛要求\n\n1. 全日制在校本科生\n2. 每队1-3人\n3. 每队可有1-2名指导教师\n4. 作品须为原创，不得侵犯他人知识产权', '## 奖项设置\n\n- 一等奖：参赛作品的5%\n- 二等奖：参赛作品的15%\n- 三等奖：参赛作品的25%\n- 优秀组织奖\n- 优秀指导教师奖', '2024-04-01 00:00:00', '2024-06-30 23:59:59', '2024-07-01 00:00:00', '2024-08-31 23:59:59', 'upcoming'),

('省级人工智能应用创新大赛', 'provincial', '省教育厅', '面向全省高校大学生的人工智能应用创新竞赛，鼓励学生将AI技术应用于实际问题解决。', '## 竞赛内容\n\n### 赛道设置\n1. **智能医疗赛道**：医疗影像分析、疾病预测等\n2. **智能交通赛道**：交通流量预测、智能调度等\n3. **智能制造赛道**：质量检测、预测性维护等\n4. **智能农业赛道**：作物识别、病虫害检测等\n\n### 比赛形式\n- 初赛：提交方案设计书\n- 复赛：原型开发与演示\n- 决赛：现场答辩', '## 参赛要求\n\n1. 本省高校在校大学生\n2. 每队2-4人\n3. 需有指导教师\n4. 作品需结合实际应用场景', '## 奖项设置\n\n- 特等奖：1队\n- 一等奖：参赛队伍的10%\n- 二等奖：参赛队伍的20%\n- 三等奖：参赛队伍的30%\n- 优秀创意奖：若干', '2024-05-01 00:00:00', '2024-05-31 23:59:59', '2024-06-01 00:00:00', '2024-06-30 23:59:59', 'upcoming'),

('校级程序设计大赛', 'school', '学校计算机学院', '面向全校学生的程序设计竞赛，旨在提高学生的编程能力和算法思维。', '## 竞赛内容\n\n### 比赛形式\n- 个人赛\n- 上机编程\n- 时长3小时\n- 5-8道编程题\n\n### 题目类型\n- 基础算法\n- 数据结构\n- 动态规划\n- 图论\n- 搜索算法', '## 参赛要求\n\n1. 本校在校生\n2. 个人参赛\n3. 熟悉C/C++、Java或Python', '## 奖项设置\n\n- 一等奖：3名\n- 二等奖：6名\n- 三等奖：10名\n- 优秀奖：若干', '2024-04-15 00:00:00', '2024-04-20 23:59:59', '2024-04-25 09:00:00', '2024-04-25 12:00:00', 'registering');
