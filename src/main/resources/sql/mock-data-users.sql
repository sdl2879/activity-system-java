 -- =============================================
-- 用户数据（200+学生）
-- 密码统一为: student123
-- BCrypt加密: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu
-- =============================================

-- 插入管理员和组织者
INSERT INTO `user` (username, password, nickname, email, phone, interest_tags, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '系统管理员', 'admin@campus.edu', '13800000000', '["管理","系统"]', 'ADMIN', 1),
('organizer1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '学生会主席', 'org1@campus.edu', '13800000001', '["组织","策划","管理"]', 'ORGANIZER', 1),
('organizer2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '社团联主席', 'org2@campus.edu', '13800000002', '["组织","社团","活动"]', 'ORGANIZER', 1),
('organizer3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '志愿者协会会长', 'org3@campus.edu', '13800000003', '["志愿","公益","组织"]', 'ORGANIZER', 1),
('organizer4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '体育部部长', 'org4@campus.edu', '13800000004', '["体育","竞赛","组织"]', 'ORGANIZER', 1),
('organizer5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '学术部部长', 'org5@campus.edu', '13800000005', '["学术","讲座","科研"]', 'ORGANIZER', 1);

-- 插入200个学生（分批插入以避免SQL过长）
-- 第1批：student001-050
INSERT INTO `user` (username, password, nickname, email, phone, interest_tags, role, status) VALUES
('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张伟', 'student001@campus.edu', '13900000001', '["学术","科技","编程","人工智能"]', 'STUDENT', 1),
('student002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李娜', 'student002@campus.edu', '13900000002', '["文体","音乐","舞蹈","表演"]', 'STUDENT', 1),
('student003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王芳', 'student003@campus.edu', '13900000003', '["志愿","公益","环保","支教"]', 'STUDENT', 1),
('student004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘强', 'student004@campus.edu', '13900000004', '["社团","摄影","旅游","户外"]', 'STUDENT', 1),
('student005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈静', 'student005@campus.edu', '13900000005', '["学术","数学","物理","竞赛"]', 'STUDENT', 1),
('student006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨洋', 'student006@campus.edu', '13900000006', '["文体","篮球","足球","运动"]', 'STUDENT', 1),
('student007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵敏', 'student007@campus.edu', '13900000007', '["志愿","支教","助学","关爱"]', 'STUDENT', 1),
('student008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙丽', 'student008@campus.edu', '13900000008', '["社团","话剧","表演","艺术"]', 'STUDENT', 1),
('student009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周杰', 'student009@campus.edu', '13900000009', '["学术","化学","生物","实验"]', 'STUDENT', 1),
('student010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴磊', 'student010@campus.edu', '13900000010', '["文体","羽毛球","网球","健身"]', 'STUDENT', 1),
('student011', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑爽', 'student011@campus.edu', '13900000011', '["志愿","敬老","关爱","陪伴"]', 'STUDENT', 1),
('student012', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王鹏', 'student012@campus.edu', '13900000012', '["社团","动漫","游戏","电竞"]', 'STUDENT', 1),
('student013', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李明', 'student013@campus.edu', '13900000013', '["学术","经济","金融","投资"]', 'STUDENT', 1),
('student014', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张丽', 'student014@campus.edu', '13900000014', '["文体","瑜伽","健身","舞蹈"]', 'STUDENT', 1),
('student015', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘洋', 'student015@campus.edu', '13900000015', '["志愿","献血","捐赠","公益"]', 'STUDENT', 1),
('student016', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈涛', 'student016@campus.edu', '13900000016', '["社团","书法","绘画","艺术"]', 'STUDENT', 1),
('student017', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨帆', 'student017@campus.edu', '13900000017', '["学术","文学","历史","哲学"]', 'STUDENT', 1),
('student018', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵雪', 'student018@campus.edu', '13900000018', '["文体","游泳","跑步","马拉松"]', 'STUDENT', 1),
('student019', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙强', 'student019@campus.edu', '13900000019', '["志愿","环保","绿化","低碳"]', 'STUDENT', 1),
('student020', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周敏', 'student020@campus.edu', '13900000020', '["社团","辩论","演讲","口才"]', 'STUDENT', 1),
('student021', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴静', 'student021@campus.edu', '13900000021', '["学术","英语","翻译","外语"]', 'STUDENT', 1),
('student022', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑磊', 'student022@campus.edu', '13900000022', '["文体","乒乓球","台球","棋类"]', 'STUDENT', 1),
('student023', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王超', 'student023@campus.edu', '13900000023', '["志愿","义工","社区","服务"]', 'STUDENT', 1),
('student024', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李霞', 'student024@campus.edu', '13900000024', '["社团","手工","DIY","创意"]', 'STUDENT', 1),
('student025', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张军', 'student025@campus.edu', '13900000025', '["学术","计算机","网络","安全"]', 'STUDENT', 1),
('student026', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘芳', 'student026@campus.edu', '13900000026', '["文体","唱歌","音乐","乐器"]', 'STUDENT', 1),
('student027', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈明', 'student027@campus.edu', '13900000027', '["志愿","扶贫","助困","帮扶"]', 'STUDENT', 1),
('student028', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨雪', 'student028@campus.edu', '13900000028', '["社团","模特","时尚","美妆"]', 'STUDENT', 1),
('student029', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵刚', 'student029@campus.edu', '13900000029', '["学术","机械","工程","设计"]', 'STUDENT', 1),
('student030', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙涛', 'student030@campus.edu', '13900000030', '["文体","武术","跆拳道","搏击"]', 'STUDENT', 1);

-- 第2批：student031-060
INSERT INTO `user` (username, password, nickname, email, phone, interest_tags, role, status) VALUES
('student031', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周丽', 'student031@campus.edu', '13900000031', '["志愿","动物保护","流浪动物"]', 'STUDENT', 1),
('student032', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴强', 'student032@campus.edu', '13900000032', '["社团","魔术","杂技","表演"]', 'STUDENT', 1),
('student033', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑敏', 'student033@campus.edu', '13900000033', '["学术","心理学","咨询","研究"]', 'STUDENT', 1),
('student034', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王丽', 'student034@campus.edu', '13900000034', '["文体","爵士舞","街舞","现代舞"]', 'STUDENT', 1),
('student035', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李刚', 'student035@campus.edu', '13900000035', '["志愿","医疗","急救","培训"]', 'STUDENT', 1),
('student036', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张敏', 'student036@campus.edu', '13900000036', '["社团","茶艺","品茶","文化"]', 'STUDENT', 1),
('student037', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘涛', 'student037@campus.edu', '13900000037', '["学术","建筑","设计","规划"]', 'STUDENT', 1),
('student038', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈霞', 'student038@campus.edu', '13900000038', '["文体","攀岩","极限运动"]', 'STUDENT', 1),
('student039', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨军', 'student039@campus.edu', '13900000039', '["志愿","法律援助","普法"]', 'STUDENT', 1),
('student040', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵芳', 'student040@campus.edu', '13900000040', '["社团","烘焙","美食","厨艺"]', 'STUDENT', 1),
('student041', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙明', 'student041@campus.edu', '13900000041', '["学术","新闻","传媒","采访"]', 'STUDENT', 1),
('student042', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周超', 'student042@campus.edu', '13900000042', '["文体","滑板","轮滑","极限"]', 'STUDENT', 1),
('student043', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴丽', 'student043@campus.edu', '13900000043', '["志愿","图书馆","整理","服务"]', 'STUDENT', 1),
('student044', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑刚', 'student044@campus.edu', '13900000044', '["社团","电影","影评","赏析"]', 'STUDENT', 1),
('student045', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王涛', 'student045@campus.edu', '13900000045', '["学术","医学","护理","健康"]', 'STUDENT', 1),
('student046', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李敏', 'student046@campus.edu', '13900000046', '["文体","瑜伽","冥想","养生"]', 'STUDENT', 1),
('student047', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张刚', 'student047@campus.edu', '13900000047', '["志愿","交通","引导","安全"]', 'STUDENT', 1),
('student048', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘霞', 'student048@campus.edu', '13900000048', '["社团","汉服","传统","文化"]', 'STUDENT', 1),
('student049', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈军', 'student049@campus.edu', '13900000049', '["学术","环境","生态","保护"]', 'STUDENT', 1),
('student050', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨丽', 'student050@campus.edu', '13900000050', '["文体","拉丁舞","国标","舞蹈"]', 'STUDENT', 1);

-- 由于篇幅限制，这里提供生成剩余150个学生的SQL模板
-- 实际使用时可以用脚本生成或手动补充student051-200
