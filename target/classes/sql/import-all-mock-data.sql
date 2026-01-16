-- =============================================
-- 模拟数据导入主脚本
-- 按顺序导入所有模拟数据
-- =============================================

-- 使用数据库
USE campus_activity;

-- 清空现有数据（可选，谨慎使用）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE user_behavior;
-- TRUNCATE TABLE system_log;
-- TRUNCATE TABLE activity_tag;
-- TRUNCATE TABLE feedback;
-- TRUNCATE TABLE check_in;
-- TRUNCATE TABLE favorite;
-- TRUNCATE TABLE comment;
-- TRUNCATE TABLE registration;
-- TRUNCATE TABLE notification;
-- TRUNCATE TABLE activity;
-- TRUNCATE TABLE user;
-- SET FOREIGN_KEY_CHECKS = 1;

-- 导入用户数据
SOURCE mock-data-users.sql;
SOURCE mock-data-users-part2.sql;
SOURCE mock-data-users-part3.sql;
SOURCE mock-data-users-part4.sql;

-- 导入活动数据
SOURCE mock-data-activities.sql;

-- 导入关联数据
SOURCE mock-data-related.sql;

-- 验证数据导入
SELECT '========== 数据导入完成 ==========' AS message;
SELECT CONCAT('用户总数: ', COUNT(*)) AS user_count FROM user;
SELECT CONCAT('活动总数: ', COUNT(*)) AS activity_count FROM activity;
SELECT CONCAT('报名总数: ', COUNT(*)) AS registration_count FROM registration;
SELECT CONCAT('评论总数: ', COUNT(*)) AS comment_count FROM comment;
SELECT CONCAT('收藏总数: ', COUNT(*)) AS favorite_count FROM favorite;
SELECT CONCAT('签到总数: ', COUNT(*)) AS check_in_count FROM check_in;
SELECT CONCAT('反馈总数: ', COUNT(*)) AS feedback_count FROM feedback;
SELECT CONCAT('用户行为总数: ', COUNT(*)) AS behavior_count FROM user_behavior;
SELECT CONCAT('系统日志总数: ', COUNT(*)) AS log_count FROM system_log;
SELECT CONCAT('活动标签总数: ', COUNT(*)) AS tag_count FROM activity_tag;
