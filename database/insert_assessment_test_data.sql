-- 插入评测汇总测试数据
-- 为用户1 (admin) 插入评测数据
INSERT INTO assessment_summary (user_id, category_id, total_score, max_score, level, rank_in_category, total_users, last_assess_time) VALUES
(1, 1, 85.00, 100, 'B', 3, 10, NOW()),
(1, 2, 78.00, 100, 'B', 5, 10, NOW()),
(1, 3, 92.00, 100, 'A', 1, 10, NOW()),
(1, 4, 88.00, 100, 'A', 2, 10, NOW()),
(1, 5, 75.00, 100, 'C', 6, 10, NOW()),
(1, 6, 82.00, 100, 'B', 4, 10, NOW());

-- 为用户2插入评测数据
INSERT INTO assessment_summary (user_id, category_id, total_score, max_score, level, rank_in_category, total_users, last_assess_time) VALUES
(2, 1, 90.00, 100, 'A', 1, 10, NOW()),
(2, 2, 85.00, 100, 'B', 3, 10, NOW()),
(2, 3, 88.00, 100, 'A', 2, 10, NOW()),
(2, 4, 80.00, 100, 'B', 4, 10, NOW()),
(2, 5, 82.00, 100, 'B', 4, 10, NOW()),
(2, 6, 78.00, 100, 'B', 5, 10, NOW());

-- 为用户3插入评测数据
INSERT INTO assessment_summary (user_id, category_id, total_score, max_score, level, rank_in_category, total_users, last_assess_time) VALUES
(3, 1, 70.00, 100, 'C', 7, 10, NOW()),
(3, 2, 65.00, 100, 'D', 8, 10, NOW()),
(3, 3, 72.00, 100, 'C', 6, 10, NOW()),
(3, 4, 75.00, 100, 'C', 6, 10, NOW()),
(3, 5, 68.00, 100, 'D', 8, 10, NOW()),
(3, 6, 70.00, 100, 'C', 7, 10, NOW());

-- 插入评测排名数据
INSERT INTO assessment_ranking (user_id, total_score, overall_rank, total_users, assess_period, period_start, period_end) VALUES
(1, 83.50, 1, 3, 'all', '2024-01-01', NOW()),
(2, 84.67, 2, 3, 'all', '2024-01-01', NOW()),
(3, 70.00, 3, 3, 'all', '2024-01-01', NOW());

-- 插入评测记录
INSERT INTO assessment_record (user_id, category_id, item_id, score, max_score, source, source_id) VALUES
(1, 1, 1, 85.00, 100, 'quiz', 1),
(1, 1, 2, 88.00, 100, 'progress', 1),
(1, 1, 3, 82.00, 100, 'quiz', 2),
(1, 2, 4, 78.00, 100, 'code', 1),
(1, 2, 5, 80.00, 100, 'project', 1),
(1, 2, 6, 76.00, 100, 'code', 2),
(1, 3, 7, 92.00, 100, 'quiz', 3),
(1, 3, 8, 94.00, 100, 'progress', 2),
(1, 3, 9, 90.00, 100, 'competition', 1),
(1, 4, 10, 88.00, 100, 'progress', 3),
(1, 4, 11, 86.00, 100, 'quiz', 4),
(1, 4, 12, 90.00, 100, 'progress', 4),
(1, 5, 13, 75.00, 100, 'quiz', 5),
(1, 5, 14, 78.00, 100, 'progress', 5),
(1, 5, 16, 72.00, 100, 'project', 2),
(1, 6, 17, 82.00, 100, 'quiz', 6),
(1, 6, 18, 85.00, 100, 'progress', 6),
(1, 6, 19, 80.00, 100, 'quiz', 7);

SELECT 'Test data inserted successfully!' as status;