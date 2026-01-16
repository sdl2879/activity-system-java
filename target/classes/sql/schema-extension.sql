-- 扩展数据库表结构

-- 签到表
CREATE TABLE IF NOT EXISTS `check_in` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `check_in_time` DATETIME NOT NULL COMMENT '签到时间',
  `check_in_type` VARCHAR(20) NOT NULL DEFAULT 'manual' COMMENT '签到方式: manual-手动, qrcode-二维码, location-定位',
  `location` VARCHAR(200) COMMENT '签到位置',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_activity` (`activity_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_check_in_time` (`check_in_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到表';

-- 活动反馈表
CREATE TABLE IF NOT EXISTS `feedback` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `overall_rating` INT NOT NULL COMMENT '总体评分 1-5',
  `content_rating` INT COMMENT '内容质量评分 1-5',
  `organization_rating` INT COMMENT '组织评分 1-5',
  `venue_rating` INT COMMENT '场地评分 1-5',
  `suggestions` TEXT COMMENT '改进建议',
  `highlights` TEXT COMMENT '亮点',
  `would_recommend` BOOLEAN DEFAULT TRUE COMMENT '是否推荐给他人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_activity` (`activity_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_rating` (`overall_rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动反馈表';

-- 系统日志表
CREATE TABLE IF NOT EXISTS `system_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '操作用户ID',
  `username` VARCHAR(50) COMMENT '操作用户名',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
  `method` VARCHAR(200) COMMENT '请求方法',
  `params` TEXT COMMENT '请求参数',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `location` VARCHAR(100) COMMENT '操作地点',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
  `error_msg` TEXT COMMENT '错误信息',
  `execution_time` INT COMMENT '执行时长(ms)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_operation` (`operation`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- 活动标签表
CREATE TABLE IF NOT EXISTS `activity_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `category` VARCHAR(50) NOT NULL COMMENT '标签分类',
  `color` VARCHAR(20) COMMENT '标签颜色',
  `icon` VARCHAR(100) COMMENT '标签图标',
  `description` VARCHAR(200) COMMENT '标签描述',
  `usage_count` INT NOT NULL DEFAULT 0 COMMENT '使用次数',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  KEY `idx_category` (`category`),
  KEY `idx_usage_count` (`usage_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动标签表';

-- 用户行为表
CREATE TABLE IF NOT EXISTS `user_behavior` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `activity_id` BIGINT COMMENT '活动ID',
  `behavior_type` VARCHAR(20) NOT NULL COMMENT '行为类型: view-浏览, click-点击, share-分享, search-搜索',
  `behavior_data` TEXT COMMENT '行为数据JSON',
  `duration` INT COMMENT '停留时长(秒)',
  `device_type` VARCHAR(20) COMMENT '设备类型: pc, mobile, tablet',
  `source` VARCHAR(50) COMMENT '来源',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_activity` (`activity_id`),
  KEY `idx_behavior_type` (`behavior_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为表';
