-- 用户表
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(50),
  `email` VARCHAR(100),
  `phone` VARCHAR(20),
  `avatar` VARCHAR(255),
  `college` VARCHAR(100) COMMENT '院系',
  `major` VARCHAR(100) COMMENT '专业',
  `student_no` VARCHAR(50) COMMENT '学号',
  `is_new_user` BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否新用户',
  `points` INT NOT NULL DEFAULT 0 COMMENT '活动积分',
  `interest_tags` TEXT COMMENT '兴趣标签JSON',
  `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/ORGANIZER/COLLEGE_ADMIN/SUPER_ADMIN',
  `status` INT NOT NULL DEFAULT 1 COMMENT '0-禁用 1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 活动表
CREATE TABLE `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT,
  `category` VARCHAR(50) NOT NULL COMMENT '学术/文体/志愿/社团',
  `tags` TEXT COMMENT '标签JSON',
  `location` VARCHAR(200),
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `score` INT NOT NULL DEFAULT 0 COMMENT '活动分值',
  `max_participants` INT NOT NULL DEFAULT 0,
  `current_participants` INT NOT NULL DEFAULT 0,
  `cover_image` VARCHAR(255),
  `attachments` TEXT COMMENT '附件JSON',
  `organizer_id` BIGINT NOT NULL,
  `organizer_name` VARCHAR(50),
  `status` INT NOT NULL DEFAULT 0 COMMENT '0-草稿 1-待审核 2-已发布 3-进行中 4-已结束 5-已取消',
  `audit_status` INT NOT NULL DEFAULT 0 COMMENT '0-待审核 1-通过 2-拒绝',
  `audit_remark` VARCHAR(500),
  `view_count` INT NOT NULL DEFAULT 0,
  `like_count` INT NOT NULL DEFAULT 0,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_organizer` (`organizer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 报名表
CREATE TABLE `registration` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `activity_id` BIGINT NOT NULL,
  `status` INT NOT NULL DEFAULT 0 COMMENT '0-已报名 1-已签到 2-已取消',
  `remark` VARCHAR(500),
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评论表
CREATE TABLE `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activity_id` BIGINT NOT NULL,
  `activity_title` VARCHAR(200),
  `user_id` BIGINT NOT NULL,
  `username` VARCHAR(50),
  `content` TEXT NOT NULL,
  `rating` INT COMMENT '1-5星评分',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_activity` (`activity_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `activity_id` BIGINT NOT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 通知表
CREATE TABLE `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT,
  `type` VARCHAR(20) NOT NULL COMMENT 'activity/system/reminder',
  `related_id` BIGINT COMMENT '关联的活动ID或其他ID',
  `is_read` BOOLEAN NOT NULL DEFAULT FALSE,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_read` (`is_read`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
