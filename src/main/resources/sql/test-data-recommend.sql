        -- 推荐算法测试数据
-- 用于验证推荐算法的准确性和多样性

-- 清空现有测试数据（可选）
-- TRUNCATE TABLE user;
-- TRUNCATE TABLE activity;
-- TRUNCATE TABLE registration;

-- 插入测试用户（密码统一为: test123）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role`, `status`, `interest_tags`) VALUES
('test_user_1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三', 'zhangsan@test.com', 'STUDENT', 1, '["AI", "机器学习", "编程", "科技"]'),
('test_user_2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四', 'lisi@test.com', 'STUDENT', 1, '["音乐", "舞蹈", "艺术", "表演"]'),
('test_user_3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五', 'wangwu@test.com', 'STUDENT', 1, '["志愿", "公益", "环保", "社会服务"]'),
('test_user_4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '赵六', 'zhaoliu@test.com', 'STUDENT', 1, '["篮球", "足球", "运动", "健身"]'),
('test_user_5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '孙七', 'sunqi@test.com', 'STUDENT', 1, '["摄影", "旅行", "户外", "探险"]');

-- 插入丰富的测试活动数据
INSERT INTO `activity` (`title`, `description`, `category`, `tags`, `location`, `start_time`, `end_time`, `max_participants`, `current_participants`, `organizer_id`, `organizer_name`, `status`, `audit_status`, `view_count`, `like_count`) VALUES
-- 学术类活动
('深度学习前沿技术讲座', '邀请知名AI专家分享最新深度学习技术和应用案例', '学术', '["AI", "深度学习", "机器学习", "科技"]', '教学楼A101', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY) + INTERVAL 2 HOUR, 100, 45, 4, '计算机学院', 2, 1, 256, 89),
('Python编程实战工作坊', '从零开始学习Python，包含实战项目演练', '学术', '["编程", "Python", "开发", "实战"]', '实验楼B203', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR, 50, 32, 4, '软件工程系', 2, 1, 189, 67),
('区块链技术与应用研讨会', '探讨区块链技术原理及其在各行业的应用', '学术', '["区块链", "技术", "金融科技"]', '图书馆报告厅', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY) + INTERVAL 2 HOUR, 80, 28, 4, '信息学院', 2, 1, 145, 52),
('数据科学与大数据分析', '大数据时代的数据分析方法和工具', '学术', '["数据分析", "大数据", "统计", "AI"]', '教学楼C305', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + INTERVAL 2 HOUR, 60, 18, 4, '数学系', 2, 1, 98, 34),
('学术论文写作指导', '如何撰写高质量的学术论文', '学术', '["论文", "写作", "学术"]', '图书馆301', DATE_ADD(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 15 DAY) + INTERVAL 2 HOUR, 40, 12, 4, '研究生院', 2, 1, 76, 28),

-- 文体类活动
('校园音乐节', '年度最盛大的音乐盛典，多个乐队精彩演出', '文体', '["音乐", "演出", "娱乐", "表演"]', '体育馆', DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY) + INTERVAL 3 HOUR, 500, 387, 4, '学生会', 2, 1, 1245, 456),
('街舞大赛', '展示你的舞技，赢取丰厚奖品', '文体', '["舞蹈", "比赛", "街舞", "表演"]', '学生活动中心', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY) + INTERVAL 2 HOUR, 100, 67, 4, '舞蹈社', 2, 1, 345, 123),
('摄影作品展览', '优秀学生摄影作品展示与交流', '文体', '["摄影", "艺术", "展览"]', '艺术楼展厅', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY), 200, 89, 4, '摄影协会', 2, 1, 234, 87),
('话剧《青春》公演', '原创话剧，讲述大学生的青春故事', '文体', '["话剧", "表演", "艺术", "戏剧"]', '大礼堂', DATE_ADD(NOW(), INTERVAL 12 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY) + INTERVAL 2 HOUR, 300, 156, 4, '话剧社', 2, 1, 456, 178),
('书法艺术交流会', '传统书法艺术的传承与创新', '文体', '["书法", "艺术", "传统文化"]', '艺术楼201', DATE_ADD(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY) + INTERVAL 2 HOUR, 50, 23, 4, '书法社', 2, 1, 112, 45),

-- 志愿类活动
('社区义工服务', '为社区老人提供陪伴和帮助', '志愿', '["志愿", "公益", "社区服务", "爱心"]', '阳光社区', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY) + INTERVAL 4 HOUR, 30, 24, 4, '志愿者协会', 2, 1, 167, 89),
('环保行动：校园清洁日', '一起为美丽校园贡献力量', '志愿', '["环保", "志愿", "公益", "校园"]', '校园各区域', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR, 100, 78, 4, '环保协会', 2, 1, 234, 98),
('支教活动招募', '前往山区小学进行为期一周的支教', '志愿', '["支教", "教育", "公益", "志愿"]', '山区小学', DATE_ADD(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 37 DAY), 20, 15, 4, '支教团', 2, 1, 189, 76),
('献血活动', '捐献热血，拯救生命', '志愿', '["献血", "公益", "健康", "爱心"]', '校医院', DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY) + INTERVAL 6 HOUR, 50, 32, 4, '红十字会', 2, 1, 145, 67),
('关爱流浪动物', '为流浪猫狗提供食物和医疗帮助', '志愿', '["动物保护", "公益", "志愿", "爱心"]', '动物救助站', DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY) + INTERVAL 3 HOUR, 25, 18, 4, '动保协会', 2, 1, 198, 89),

-- 社团类活动
('篮球友谊赛', '院系篮球对抗赛，展现团队精神', '社团', '["篮球", "运动", "比赛", "团队"]', '篮球场', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 2 HOUR, 30, 26, 4, '篮球社', 2, 1, 289, 112),
('登山徒步活动', '挑战自我，征服高峰', '社团', '["登山", "户外", "运动", "探险"]', '凤凰山', DATE_ADD(NOW(), INTERVAL 9 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY) + INTERVAL 8 HOUR, 40, 31, 4, '登山协会', 2, 1, 234, 98),
('动漫展览会', '二次元文化交流与cosplay表演', '社团', '["动漫", "cosplay", "二次元", "娱乐"]', '学生活动中心', DATE_ADD(NOW(), INTERVAL 11 DAY), DATE_ADD(NOW(), INTERVAL 11 DAY) + INTERVAL 5 HOUR, 200, 145, 4, '动漫社', 2, 1, 567, 234),
('创业项目路演', '大学生创业项目展示与投资对接', '社团', '["创业", "商业", "项目", "投资"]', '创业园', DATE_ADD(NOW(), INTERVAL 13 DAY), DATE_ADD(NOW(), INTERVAL 13 DAY) + INTERVAL 3 HOUR, 80, 45, 4, '创业社', 2, 1, 178, 67),
('英语角交流活动', '提升英语口语，结交国际友人', '社团', '["英语", "语言", "交流", "学习"]', '外语楼广场', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY) + INTERVAL 2 HOUR, 60, 42, 4, '英语社', 2, 1, 156, 54);

-- 插入测试报名记录（模拟用户行为）
-- 用户1（AI爱好者）报名了AI相关活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(5, 1, 0),  -- 深度学习讲座
(5, 2, 0),  -- Python工作坊
(5, 4, 0);  -- 数据科学

-- 用户2（艺术爱好者）报名了文体活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(6, 6, 0),  -- 音乐节
(6, 7, 0),  -- 街舞大赛
(6, 8, 0);  -- 摄影展

-- 用户3（志愿者）报名了公益活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(7, 11, 0), -- 社区义工
(7, 12, 0), -- 环保行动
(7, 14, 0); -- 献血活动

-- 用户4（运动爱好者）报名了体育活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(8, 16, 0), -- 篮球赛
(8, 17, 0); -- 登山活动

-- 用户5（摄影爱好者）报名了相关活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(9, 8, 0),  -- 摄影展
(9, 17, 0); -- 登山（拍照）

-- 创建一些交叉报名（用于协同过滤测试）
-- 多个用户报名同一活动
INSERT INTO `registration` (`user_id`, `activity_id`, `status`) VALUES
(5, 6, 0),  -- AI爱好者也喜欢音乐节
(6, 1, 0),  -- 艺术爱好者也关注AI
(7, 6, 0),  -- 志愿者也喜欢音乐
(8, 6, 0);  -- 运动爱好者也喜欢音乐

-- 验证推荐算法的SQL查询
-- 查看用户1的兴趣标签
-- SELECT id, username, interest_tags FROM user WHERE id = 5;

-- 查看用户1已报名的活动
-- SELECT a.* FROM activity a 
-- INNER JOIN registration r ON a.id = r.activity_id 
-- WHERE r.user_id = 5;

-- 查看与用户1兴趣匹配的活动
-- SELECT * FROM activity 
-- WHERE status = 2 
-- AND (tags LIKE '%AI%' OR tags LIKE '%机器学习%' OR tags LIKE '%编程%' OR tags LIKE '%科技%')
-- ORDER BY view_count DESC;
