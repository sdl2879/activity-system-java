-- 插入测试标签数据
INSERT INTO activity_tag (name, category, color, description, usage_count, status, sort_order) VALUES
('讲座', '学术', '#409EFF', '学术讲座类活动', 15, 1, 1),
('研讨会', '学术', '#409EFF', '学术研讨会', 12, 1, 2),
('论文', '学术', '#409EFF', '论文相关活动', 8, 1, 3),
('篮球', '文体', '#67C23A', '篮球运动', 20, 1, 1),
('足球', '文体', '#67C23A', '足球运动', 18, 1, 2),
('羽毛球', '文体', '#67C23A', '羽毛球运动', 15, 1, 3),
('音乐会', '文体', '#67C23A', '音乐演出', 10, 1, 4),
('环保', '志愿', '#E6A23C', '环保志愿活动', 25, 1, 1),
('支教', '志愿', '#E6A23C', '支教志愿活动', 12, 1, 2),
('敬老', '志愿', '#E6A23C', '敬老志愿活动', 10, 1, 3),
('社团招新', '社团', '#F56C6C', '社团招新活动', 30, 1, 1),
('社团活动', '社团', '#F56C6C', '社团日常活动', 22, 1, 2),
('社团展示', '社团', '#F56C6C', '社团成果展示', 15, 1, 3);

-- 插入测试签到数据（假设活动ID 1-5，用户ID 1-10）
INSERT INTO check_in (activity_id, user_id, check_in_time, check_in_type, location) VALUES
(1, 1, '2026-02-01 09:00:00', 'manual', '教学楼A101'),
(1, 2, '2026-02-01 09:05:00', 'qrcode', '教学楼A101'),
(1, 3, '2026-02-01 09:10:00', 'location', '教学楼A101'),
(2, 1, '2026-02-02 14:00:00', 'manual', '体育馆'),
(2, 4, '2026-02-02 14:05:00', 'qrcode', '体育馆'),
(3, 2, '2026-02-03 10:00:00', 'manual', '图书馆报告厅'),
(3, 5, '2026-02-03 10:10:00', 'qrcode', '图书馆报告厅'),
(4, 3, '2026-02-04 15:00:00', 'location', '操场'),
(5, 1, '2026-02-05 16:00:00', 'manual', '学生活动中心');

-- 插入测试反馈数据
INSERT INTO feedback (activity_id, user_id, overall_rating, content_rating, organization_rating, venue_rating, suggestions, highlights, would_recommend) VALUES
(1, 1, 5, 5, 5, 4, '希望能提供更多互动环节', '讲师讲解非常清晰，内容丰富', TRUE),
(1, 2, 4, 4, 5, 4, '时间可以再长一些', '学到了很多新知识', TRUE),
(2, 1, 5, 5, 5, 5, '非常完美的活动', '组织有序，氛围很好', TRUE),
(2, 4, 4, 4, 4, 5, '可以增加一些奖品', '场地很棒', TRUE),
(3, 2, 5, 5, 4, 5, '希望多举办类似活动', '内容很有深度', TRUE),
(3, 5, 4, 5, 4, 4, '签到流程可以优化', '收获很大', TRUE);

-- 插入测试用户行为数据
INSERT INTO user_behavior (user_id, activity_id, behavior_type, duration, device_type, source) VALUES
(1, 1, 'view', 120, 'mobile', 'home'),
(1, 2, 'view', 90, 'mobile', 'recommend'),
(1, 3, 'click', 30, 'mobile', 'search'),
(2, 1, 'view', 150, 'pc', 'home'),
(2, 2, 'view', 80, 'pc', 'category'),
(3, 1, 'view', 100, 'mobile', 'recommend'),
(3, 4, 'click', 45, 'mobile', 'hot'),
(4, 2, 'view', 110, 'tablet', 'home'),
(5, 3, 'view', 95, 'mobile', 'search'),
(1, NULL, 'search', NULL, 'mobile', 'home');

-- 插入测试系统日志数据
INSERT INTO system_log (user_id, username, operation, method, params, ip, status, execution_time) VALUES
(1, 'admin', '用户登录', 'POST /api/auth/login', '{"username":"admin"}', '127.0.0.1', 1, 150),
(1, 'admin', '创建活动', 'POST /api/activities', '{"title":"测试活动"}', '127.0.0.1', 1, 200),
(2, 'organizer1', '用户登录', 'POST /api/auth/login', '{"username":"organizer1"}', '192.168.1.100', 1, 120),
(2, 'organizer1', '编辑活动', 'PUT /api/activities/1', '{"title":"更新活动"}', '192.168.1.100', 1, 180),
(3, 'student1', '用户登录', 'POST /api/auth/login', '{"username":"student1"}', '192.168.1.101', 1, 100),
(3, 'student1', '报名活动', 'POST /api/registrations', '{"activityId":1}', '192.168.1.101', 1, 160);
