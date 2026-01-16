-- =============================================
-- 数据库：校园活动管理系统
-- 描述：包含用户、活动、报名、评论、收藏及通知模块
-- =============================================

-- ----------------------------
-- 1. 用户表 (user)
-- 描述：存储系统所有用户的基础信息、校园信息及权限状态
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                        `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '登录用户名，全局唯一',
                        `password` VARCHAR(255) NOT NULL COMMENT '加密后的登录密码',
                        `nickname` VARCHAR(50) DEFAULT NULL COMMENT '用户昵称，用于前端展示',
                        `email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱，用于接收通知或找回密码',
                        `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码，用于短信验证或联系',
                        `avatar` VARCHAR(255) DEFAULT NULL COMMENT '用户头像URL地址',
                        `college` VARCHAR(100) DEFAULT NULL COMMENT '所属院系/学院名称',
                        `major` VARCHAR(100) DEFAULT NULL COMMENT '所属专业名称',
                        `student_no` VARCHAR(50) DEFAULT NULL COMMENT '学号，用于身份核验',
                        `is_new_user` BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否为新注册用户：TRUE-是，FALSE-否（用于新手引导逻辑）',
                        `points` INT NOT NULL DEFAULT 0 COMMENT '用户活动积分，用于兑换奖励或评级',
                        `interest_tags` TEXT DEFAULT NULL COMMENT '兴趣标签集合，JSON格式存储，例如 ["篮球", "编程", "志愿"]',
                        `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '用户角色枚举：STUDENT(学生), ORGANIZER(活动组织者), COLLEGE_ADMIN(院系管理员), SUPER_ADMIN(超级管理员)',
                        `status` INT NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用/封禁，1-正常',
                        `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '账号创建时间',
                        `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '账号信息最后更新时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`),
                        KEY `idx_student_no` (`student_no`),
                        KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户基础信息表';

-- ----------------------------
-- 2. 活动表 (activity)
-- 描述：存储活动的详细信息、状态流转及统计数据
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
                            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                            `title` VARCHAR(200) NOT NULL COMMENT '活动标题',
                            `description` TEXT DEFAULT NULL COMMENT '活动详细描述，支持富文本',
                            `category` VARCHAR(50) NOT NULL COMMENT '活动分类：学术/文体/志愿/社团',
                            `tags` TEXT DEFAULT NULL COMMENT '活动标签集合，JSON格式存储',
                            `location` VARCHAR(200) DEFAULT NULL COMMENT '活动举办地点',
                            `start_time` DATETIME NOT NULL COMMENT '活动开始时间',
                            `end_time` DATETIME NOT NULL COMMENT '活动结束时间',
                            `score` INT NOT NULL DEFAULT 0 COMMENT '活动分值，参与者可获得的活动积分',
                            `max_participants` INT NOT NULL DEFAULT 0 COMMENT '最大报名人数，0表示不限人数',
                            `current_participants` INT NOT NULL DEFAULT 0 COMMENT '当前已报名人数',
                            `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '活动封面图片URL',
                            `attachments` TEXT DEFAULT NULL COMMENT '活动附件列表，JSON格式存储',
                            `organizer_id` BIGINT NOT NULL COMMENT '组织者用户ID，关联user表',
                            `organizer_name` VARCHAR(50) NOT NULL COMMENT '组织者名称冗余字段，便于快速展示',
                            `status` INT NOT NULL DEFAULT 0 COMMENT '活动生命周期状态：0-草稿，1-待审核，2-已发布，3-进行中，4-已结束，5-已取消',
                            `audit_status` INT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
                            `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核拒绝原因或备注',
                            `view_count` INT NOT NULL DEFAULT 0 COMMENT '活动浏览量统计',
                            `like_count` INT NOT NULL DEFAULT 0 COMMENT '活动点赞量统计',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '活动创建时间',
                            `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '活动信息最后更新时间',
                            PRIMARY KEY (`id`),
                            KEY `idx_organizer` (`organizer_id`),
                            KEY `idx_status` (`status`),
                            KEY `idx_category` (`category`),
                            KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动信息表';

-- ----------------------------
-- 3. 报名表 (registration)
-- 描述：记录用户与活动的报名关系及签到状态
-- ----------------------------
DROP TABLE IF EXISTS `registration`;
CREATE TABLE `registration` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                                `user_id` BIGINT NOT NULL COMMENT '报名用户ID，关联user表',
                                `activity_id` BIGINT NOT NULL COMMENT '活动ID，关联activity表',
                                `status` INT NOT NULL DEFAULT 0 COMMENT '报名状态：0-已报名，1-已签到，2-已取消',
                                `remark` VARCHAR(500) DEFAULT NULL COMMENT '报名备注或取消原因',
                                `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
                                `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '报名状态最后更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
                                KEY `idx_user` (`user_id`),
                                KEY `idx_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ----------------------------
-- 4. 评论表 (comment)
-- 描述：存储用户对活动的评价和反馈
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                           `activity_id` BIGINT NOT NULL COMMENT '关联活动ID',
                           `activity_title` VARCHAR(200) DEFAULT NULL COMMENT '活动标题冗余字段，便于列表展示',
                           `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
                           `username` VARCHAR(50) DEFAULT NULL COMMENT '评论用户名冗余字段',
                           `content` TEXT NOT NULL COMMENT '评论内容',
                           `rating` INT DEFAULT NULL COMMENT '评分：1-5星',
                           `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论发布时间',
                           PRIMARY KEY (`id`),
                           KEY `idx_activity` (`activity_id`),
                           KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动评论表';

-- ----------------------------
-- 5. 收藏表 (favorite)
-- 描述：记录用户收藏的活动
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
                            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                            `user_id` BIGINT NOT NULL COMMENT '收藏用户ID',
                            `activity_id` BIGINT NOT NULL COMMENT '被收藏活动ID',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
                            KEY `idx_user` (`user_id`),
                            KEY `idx_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动收藏表';

-- ----------------------------
-- 6. 通知表 (notification)
-- 描述：系统向用户发送的各类通知消息
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
                                `user_id` BIGINT NOT NULL COMMENT '接收通知的用户ID',
                                `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
                                `content` TEXT DEFAULT NULL COMMENT '通知详细内容',
                                `type` VARCHAR(20) NOT NULL COMMENT '通知类型：activity(活动相关), system(系统公告), reminder(提醒)',
                                `related_id` BIGINT DEFAULT NULL COMMENT '关联业务ID，如活动ID',
                                `is_read` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已读：TRUE-已读，FALSE-未读',
                                `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '通知发送时间',
                                PRIMARY KEY (`id`),
                                KEY `idx_user` (`user_id`),
                                KEY `idx_read` (`is_read`),
                                KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';