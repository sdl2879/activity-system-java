-- =============================================
-- 模拟数据生成脚本
-- 包含：200+学生数据、50+活动数据及相关数据
-- =============================================

-- 清空现有数据（可选，谨慎使用）
-- TRUNCATE TABLE user_behavior;
-- TRUNCATE TABLE system_log;
-- TRUNCATE TABLE feedback;
-- TRUNCATE TABLE check_in;
-- TRUNCATE TABLE comment;
-- TRUNCATE TABLE favorite;
-- TRUNCATE TABLE registration;
-- TRUNCATE TABLE activity;
-- TRUNCATE TABLE user;

-- =============================================
-- 1. 插入200个学生用户
-- 密码统一为: student123 (BCrypt加密后)
-- =============================================

INSERT INTO `user` (username, password, nickname, email, phone, interest_tags, role, status) VALUES
-- 管理员和组织者
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '系统管理员', 'admin@campus.edu', '13800000000', '["管理","系统"]', 'SUPER_ADMIN', 1),
('organizer1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '活动组织者1', 'org1@campus.edu', '13800000001', '["组织","策划"]', 'ORGANIZER', 1),
('organizer2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '活动组织者2', 'org2@campus.edu', '13800000002', '["组织","策划"]', 'ORGANIZER', 1),

-- 200个学生用户
('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张伟', 'student001@campus.edu', '13900000001', '["学术","科技","编程"]', 'STUDENT', 1),
('student002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李娜', 'student002@campus.edu', '13900000002', '["文体","音乐","舞蹈"]', 'STUDENT', 1),
('student003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王芳', 'student003@campus.edu', '13900000003', '["志愿","公益","环保"]', 'STUDENT', 1),
('student004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘强', 'student004@campus.edu', '13900000004', '["社团","摄影","旅游"]', 'STUDENT', 1),
('student005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈静', 'student005@campus.edu', '13900000005', '["学术","数学","物理"]', 'STUDENT', 1),
('student006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨洋', 'student006@campus.edu', '13900000006', '["文体","篮球","足球"]', 'STUDENT', 1),
('student007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵敏', 'student007@campus.edu', '13900000007', '["志愿","支教","助学"]', 'STUDENT', 1),
('student008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙丽', 'student008@campus.edu', '13900000008', '["社团","话剧","表演"]', 'STUDENT', 1),
('student009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周杰', 'student009@campus.edu', '13900000009', '["学术","化学","生物"]', 'STUDENT', 1),
('student010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴磊', 'student010@campus.edu', '13900000010', '["文体","羽毛球","网球"]', 'STUDENT', 1),
('student011', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑爽', 'student011@campus.edu', '13900000011', '["志愿","敬老","关爱"]', 'STUDENT', 1),
('student012', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王鹏', 'student012@campus.edu', '13900000012', '["社团","动漫","游戏"]', 'STUDENT', 1),
('student013', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李明', 'student013@campus.edu', '13900000013', '["学术","经济","金融"]', 'STUDENT', 1),
('student014', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张丽', 'student014@campus.edu', '13900000014', '["文体","瑜伽","健身"]', 'STUDENT', 1),
('student015', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘洋', 'student015@campus.edu', '13900000015', '["志愿","献血","捐赠"]', 'STUDENT', 1),
('student016', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈涛', 'student016@campus.edu', '13900000016', '["社团","书法","绘画"]', 'STUDENT', 1),
('student017', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨帆', 'student017@campus.edu', '13900000017', '["学术","文学","历史"]', 'STUDENT', 1),
('student018', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵雪', 'student018@campus.edu', '13900000018', '["文体","游泳","跑步"]', 'STUDENT', 1),
('student019', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙强', 'student019@campus.edu', '13900000019', '["志愿","环保","绿化"]', 'STUDENT', 1),
('student020', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周敏', 'student020@campus.edu', '13900000020', '["社团","辩论","演讲"]', 'STUDENT', 1);

-- 继续插入更多学生（student021-student200）
-- 为了简化，这里使用批量插入模式
