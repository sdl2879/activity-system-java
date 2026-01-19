-- 初始化-管理员账号 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`, `interest_tags`) 
VALUES ('admin', '$2a$10$M7XMG03zxfaDCV/9bKCvCOAJrMx.u.NThl6RPSKqwZeM0qBcMnX.e', '管理员', 'SUPER_ADMIN', 1, '[]');

-- 初始化测试-学生账号 (密码: student123)
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role`, `status`, `interest_tags`) 
VALUES 
('student1', '$2a$10$LFdgrHLGSTQski3qdiAccOlJ6M.0jhexOedMO5uLJE5hDo.RwXuhK', '张三', 'zhangsan@example.com', 'STUDENT', 1, '["学术", "科技"]'),
('student2', '$2a$10$LFdgrHLGSTQski3qdiAccOlJ6M.0jhexOedMO5uLJE5hDo.RwXuhK', '李四', 'lisi@example.com', 'STUDENT', 1, '["文体", "音乐"]'),
('student3', '$2a$10$LFdgrHLGSTQski3qdiAccOlJ6M.0jhexOedMO5uLJE5hDo.RwXuhK', '王五', 'wangwu@example.com', 'STUDENT', 1, '["志愿", "公益"]');

-- 初始化活动组织者账号 (密码: organizer123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) 
VALUES ('organizer1', '$2a$10$wF3bonHZJPUUdUxdt2LMXuOjhBqID/yBrSCTx.qGmD2BzkeH/RnvW', '活动组织者', 'ORGANIZER', 1);

-- 初始化测试活动数据
INSERT INTO `activity` (`title`, `description`, `category`, `tags`, `location`, `start_time`, `end_time`, `max_participants`, `current_participants`, `organizer_id`, `organizer_name`, `status`, `audit_status`, `view_count`, `like_count`) 
VALUES 
('人工智能技术讲座', 'AI技术前沿分享，邀请业界专家讲解最新AI发展趋势', '学术', '["AI", "科技", "讲座"]', '教学楼A101', '2026-02-10 14:00:00', '2026-02-10 16:00:00', 100, 35, 4, '活动组织者', 2, 1, 156, 42),
('校园音乐节', '年度校园音乐盛典，多个乐队精彩演出', '文体', '["音乐", "演出"]', '体育馆', '2026-02-15 18:00:00', '2026-02-15 21:00:00', 500, 287, 4, '活动组织者', 2, 1, 523, 198),
('志愿者招募', '社区服务志愿者招募，为社区老人提供帮助', '志愿', '["志愿", "公益"]', '社区服务中心', '2026-02-12 09:00:00', '2026-02-12 17:00:00', 50, 28, 4, '活动组织者', 2, 1, 89, 31),
('编程马拉松', '24小时编程挑战赛，优胜者有丰厚奖品', '学术', '["编程", "竞赛", "科技"]', '图书馆', '2026-02-20 09:00:00', '2026-02-21 09:00:00', 80, 56, 4, '活动组织者', 2, 1, 234, 87),
('篮球友谊赛', '院系篮球友谊赛，欢迎所有篮球爱好者参加', '文体', '["篮球", "运动"]', '篮球场', '2026-02-08 15:00:00', '2026-02-08 17:00:00', 30, 24, 4, '活动组织者', 2, 1, 145, 52);
