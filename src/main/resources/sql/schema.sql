-- =============================================
-- 健康管理平台 (Jiankang) 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS jiankang DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE jiankang;

-- =============================================
-- 1. 用户表
-- =============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `height` DECIMAL(5,1) DEFAULT NULL COMMENT '身高(cm)',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0=未设置, 1=男, 2=女',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER=普通用户, ADMIN=管理员',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=未删除, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 2. 每日打卡表
-- =============================================
DROP TABLE IF EXISTS `daily_checkin`;
CREATE TABLE `daily_checkin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '打卡ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `checkin_date` DATE NOT NULL COMMENT '打卡日期',
    `mood` VARCHAR(20) DEFAULT NULL COMMENT '心情: happy=开心, normal=一般, sad=难过, angry=生气',
    `exercise_type` VARCHAR(50) DEFAULT NULL COMMENT '运动类型: running=跑步, walking=散步, cycling=骑行, swimming=游泳, yoga=瑜伽, gym=健身, other=其他',
    `exercise_duration` INT DEFAULT 0 COMMENT '运动时长(分钟)',
    `water` INT DEFAULT 0 COMMENT '饮水量(ml)',
    `steps` INT DEFAULT 0 COMMENT '步数',
    `weight` DECIMAL(5,1) DEFAULT NULL COMMENT '当日体重(kg)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `checkin_date`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_checkin_date` (`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日打卡表';

-- =============================================
-- 3. 体重记录表
-- =============================================
DROP TABLE IF EXISTS `weight_record`;
CREATE TABLE `weight_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `weight` DECIMAL(5,1) NOT NULL COMMENT '体重(kg)',
    `bmi` DECIMAL(4,1) DEFAULT NULL COMMENT 'BMI值（自动计算）',
    `note` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体重记录表';

-- =============================================
-- 4. 作息饮食记录表
-- =============================================
DROP TABLE IF EXISTS `routine_record`;
CREATE TABLE `routine_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `sleep_start` DATETIME DEFAULT NULL COMMENT '睡眠开始时间',
    `sleep_end` DATETIME DEFAULT NULL COMMENT '睡眠结束时间',
    `sleep_duration` DECIMAL(4,1) DEFAULT NULL COMMENT '睡眠时长(小时，自动计算)',
    `breakfast` VARCHAR(255) DEFAULT NULL COMMENT '早餐内容',
    `lunch` VARCHAR(255) DEFAULT NULL COMMENT '午餐内容',
    `dinner` VARCHAR(255) DEFAULT NULL COMMENT '晚餐内容',
    `snack` VARCHAR(255) DEFAULT NULL COMMENT '零食/加餐',
    `notes` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作息饮食记录表';

-- =============================================
-- 5. 健康目标表
-- =============================================
DROP TABLE IF EXISTS `health_goal`;
CREATE TABLE `health_goal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '目标ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `goal_type` VARCHAR(30) NOT NULL COMMENT '目标类型: weight=体重(kg), steps=步数, water=饮水(ml), exercise=运动时长(分钟), sleep=睡眠时长(小时)',
    `goal_value` DECIMAL(8,1) NOT NULL COMMENT '目标值',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_type` (`user_id`, `goal_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康目标表';

-- =============================================
-- 6. 成就徽章表
-- =============================================
DROP TABLE IF EXISTS `achievement`;
CREATE TABLE `achievement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成就ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `achievement_type` VARCHAR(30) NOT NULL COMMENT '成就类型',
    `unlocked_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '解锁时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_type`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就徽章表';

-- =============================================
-- 7. 健康小贴士表
-- =============================================
DROP TABLE IF EXISTS `health_tip`;
CREATE TABLE `health_tip` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '小贴士ID',
    `content` VARCHAR(500) NOT NULL COMMENT '小贴士内容',
    `category` VARCHAR(30) DEFAULT 'general' COMMENT '分类: general=通用, exercise=运动, diet=饮食, sleep=睡眠, mental=心理',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康小贴士表';

