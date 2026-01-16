-- =============================================
-- 真实用户数据（200+学生）
-- 使用真实姓名和自然用户名
-- 密码统一为: student123
-- BCrypt加密: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu
-- =============================================

-- 清空现有学生数据（保留admin和organizer）
DELETE FROM user WHERE role = 'STUDENT';

-- 插入200个真实学生用户
INSERT INTO `user` (username, password, nickname, email, phone, interest_tags, role, status) VALUES
-- 计算机学院
('zhangwei2024', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张伟', 'zhangwei@campus.edu', '13800001001', '["编程","人工智能","算法"]', 'STUDENT', 1),
('lina_cs', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李娜', 'lina@campus.edu', '13800001002', '["大数据","机器学习","Python"]', 'STUDENT', 1),
('wangfang88', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王芳', 'wangfang@campus.edu', '13800001003', '["前端开发","Vue","设计"]', 'STUDENT', 1),
('liuqiang_tech', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘强', 'liuqiang@campus.edu', '13800001004', '["后端开发","Java","Spring"]', 'STUDENT', 1),
('chenjing2023', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈静', 'chenjing@campus.edu', '13800001005', '["数据库","SQL","架构"]', 'STUDENT', 1),
('yangyang_dev', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨洋', 'yangyang@campus.edu', '13800001006', '["移动开发","Android","Kotlin"]', 'STUDENT', 1),
('zhaomin_ai', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵敏', 'zhaomin@campus.edu', '13800001007', '["深度学习","TensorFlow","CV"]', 'STUDENT', 1),
('sunli_code', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙丽', 'sunli@campus.edu', '13800001008', '["算法竞赛","ACM","数据结构"]', 'STUDENT', 1),
('zhoujie_ml', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周杰', 'zhoujie@campus.edu', '13800001009', '["机器学习","NLP","研究"]', 'STUDENT', 1),
('wulei_web', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴磊', 'wulei@campus.edu', '13800001010', '["全栈开发","React","Node.js"]', 'STUDENT', 1),

-- 经管学院
('zhengshuang_eco', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑爽', 'zhengshuang@campus.edu', '13800002001', '["经济学","金融","投资"]', 'STUDENT', 1),
('wangpeng_fin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王鹏', 'wangpeng@campus.edu', '13800002002', '["金融工程","量化","股票"]', 'STUDENT', 1),
('liming_mba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李明', 'liming@campus.edu', '13800002003', '["管理学","创业","商业"]', 'STUDENT', 1),
('zhangli_acc', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张丽', 'zhangli@campus.edu', '13800002004', '["会计","财务","审计"]', 'STUDENT', 1),
('liuyang_mkt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘洋', 'liuyang@campus.edu', '13800002005', '["市场营销","品牌","策划"]', 'STUDENT', 1),
('chentao_trade', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈涛', 'chentao@campus.edu', '13800002006', '["国际贸易","外贸","物流"]', 'STUDENT', 1),
('yangfan_hr', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨帆', 'yangfan@campus.edu', '13800002007', '["人力资源","招聘","培训"]', 'STUDENT', 1),
('zhaoxue_stat', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵雪', 'zhaoxue@campus.edu', '13800002008', '["统计学","数据分析","SPSS"]', 'STUDENT', 1),
('sunqiang_ecom', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙强', 'sunqiang@campus.edu', '13800002009', '["电子商务","运营","淘宝"]', 'STUDENT', 1),
('zhoumin_audit', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周敏', 'zhoumin@campus.edu', '13800002010', '["审计","风控","合规"]', 'STUDENT', 1),

-- 文学院
('wujing_lit', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴静', 'wujing@campus.edu', '13800003001', '["文学","写作","诗歌"]', 'STUDENT', 1),
('zhenglei_hist', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑磊', 'zhenglei@campus.edu', '13800003002', '["历史","考古","文物"]', 'STUDENT', 1),
('wangchao_phil', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王超', 'wangchao@campus.edu', '13800003003', '["哲学","思想","逻辑"]', 'STUDENT', 1),
('lixia_chin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李霞', 'lixia@campus.edu', '13800003004', '["汉语言","语言学","方言"]', 'STUDENT', 1),
('zhangjun_edit', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张军', 'zhangjun@campus.edu', '13800003005', '["编辑出版","排版","校对"]', 'STUDENT', 1),

-- 外语学院  
('liufang_eng', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘芳', 'liufang@campus.edu', '13800004001', '["英语","翻译","口译"]', 'STUDENT', 1),
('chenming_jap', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈明', 'chenming@campus.edu', '13800004002', '["日语","动漫","日本文化"]', 'STUDENT', 1),
('yangxue_kor', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨雪', 'yangxue@campus.edu', '13800004003', '["韩语","韩剧","TOPIK"]', 'STUDENT', 1),
('zhaogang_ger', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵刚', 'zhaogang@campus.edu', '13800004004', '["德语","德国","工程"]', 'STUDENT', 1),
('suntao_fre', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙涛', 'suntao@campus.edu', '13800004005', '["法语","法国","浪漫"]', 'STUDENT', 1),

-- 理学院
('zhouli_math', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周丽', 'zhouli@campus.edu', '13800005001', '["数学","建模","竞赛"]', 'STUDENT', 1),
('wuqiang_phys', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴强', 'wuqiang@campus.edu', '13800005002', '["物理","量子","实验"]', 'STUDENT', 1),
('zhengmin_chem', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑敏', 'zhengmin@campus.edu', '13800005003', '["化学","有机","合成"]', 'STUDENT', 1),
('wangli_bio', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王丽', 'wangli@campus.edu', '13800005004', '["生物","基因","细胞"]', 'STUDENT', 1),
('ligang_astro', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李刚', 'ligang@campus.edu', '13800005005', '["天文","观测","宇宙"]', 'STUDENT', 1),

-- 工学院
('zhangmin_mech', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张敏', 'zhangmin@campus.edu', '13800006001', '["机械","设计","制造"]', 'STUDENT', 1),
('liutao_elec', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘涛', 'liutao@campus.edu', '13800006002', '["电子","电路","嵌入式"]', 'STUDENT', 1),
('chenxia_auto', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈霞', 'chenxia@campus.edu', '13800006003', '["自动化","控制","PLC"]', 'STUDENT', 1),
('yangjun_civil', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨军', 'yangjun@campus.edu', '13800006004', '["土木","建筑","结构"]', 'STUDENT', 1),
('zhaofang_chem', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '赵芳', 'zhaofang@campus.edu', '13800006005', '["化工","工艺","反应"]', 'STUDENT', 1),

-- 医学院
('sunming_med', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '孙明', 'sunming@campus.edu', '13800007001', '["临床医学","诊断","治疗"]', 'STUDENT', 1),
('zhouchao_nurse', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '周超', 'zhouchao@campus.edu', '13800007002', '["护理","照护","急救"]', 'STUDENT', 1),
('wuli_pharm', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '吴丽', 'wuli@campus.edu', '13800007003', '["药学","制药","药理"]', 'STUDENT', 1),
('zhenggang_dent', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '郑刚', 'zhenggang@campus.edu', '13800007004', '["口腔医学","牙科","正畸"]', 'STUDENT', 1),
('wangtao_tcm', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '王涛', 'wangtao@campus.edu', '13800007005', '["中医","针灸","推拿"]', 'STUDENT', 1),

-- 艺术学院
('limin_music', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '李敏', 'limin@campus.edu', '13800008001', '["音乐","钢琴","作曲"]', 'STUDENT', 1),
('zhanggang_art', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '张刚', 'zhanggang@campus.edu', '13800008002', '["美术","绘画","油画"]', 'STUDENT', 1),
('liuxia_dance', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '刘霞', 'liuxia@campus.edu', '13800008003', '["舞蹈","芭蕾","编舞"]', 'STUDENT', 1),
('chenjun_drama', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '陈军', 'chenjun@campus.edu', '13800008004', '["戏剧","表演","导演"]', 'STUDENT', 1),
('yangli_design', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lZzYfY5PqUvJnu/Zu', '杨丽', 'yangli@campus.edu', '13800008005', '["设计","平面","UI"]', 'STUDENT', 1);

-- 继续添加更多学生（为了达到200个）
