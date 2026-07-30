-- ============================================================
-- 瑞吉外卖升级模块建表脚本
-- 使用前提：已导入标准瑞吉外卖完整 SQL（reggie 库基础表已存在）
-- ============================================================

-- 1. 优惠券
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT NOT NULL COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  `coupon_type` INT NOT NULL COMMENT '优惠券类型：1-满减券，2-折扣券',
  `full_money` DECIMAL(10,2) DEFAULT NULL COMMENT '满减门槛金额（仅满减券使用）',
  `reduce_money` DECIMAL(10,2) DEFAULT NULL COMMENT '减免金额（仅满减券使用）',
  `discount` DECIMAL(3,2) DEFAULT NULL COMMENT '折扣率（仅折扣券使用，如0.8表示8折）',
  `valid_day` INT NOT NULL COMMENT '有效期天数',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态：0-停用，1-启用',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人',
  `update_user` BIGINT DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `receive_time` DATETIME NOT NULL COMMENT '领取时间',
  `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
  `status` INT NOT NULL DEFAULT 0 COMMENT '状态：0-未使用，1-已使用，2-已过期',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  INDEX idx_user_id (`user_id`),
  INDEX idx_coupon_id (`coupon_id`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户领取优惠券表';

-- 2. 订单评价
CREATE TABLE IF NOT EXISTS `order_comment` (
  `id` BIGINT NOT NULL COMMENT '主键',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `score` DECIMAL(2,1) NOT NULL COMMENT '评分 1-5',
  `content` VARCHAR(500) NOT NULL COMMENT '评价内容',
  `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片，逗号分隔',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态 0-隐藏 1-显示',
  `create_time` DATETIME DEFAULT NULL,
  `update_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

CREATE TABLE IF NOT EXISTS `dish_comment` (
  `id` BIGINT NOT NULL COMMENT '主键',
  `comment_id` BIGINT NOT NULL COMMENT '订单评价主表ID',
  `dish_id` BIGINT NOT NULL COMMENT '菜品ID',
  `dish_score` DECIMAL(2,1) NOT NULL COMMENT '菜品评分',
  `dish_content` VARCHAR(300) DEFAULT NULL COMMENT '菜品评价内容',
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_comment_id` (`comment_id`),
  KEY `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品评价表';

-- 3. 客服聊天
CREATE TABLE IF NOT EXISTS `chat_session` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `store_id` BIGINT NOT NULL COMMENT '店铺ID',
  `status` TINYINT DEFAULT 0 COMMENT '0-进行中 1-已关闭',
  `title` VARCHAR(100) DEFAULT '客户咨询',
  `create_time` DATETIME NOT NULL,
  `update_time` DATETIME NOT NULL,
  `close_time` DATETIME DEFAULT NULL,
  `is_deleted` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_store_id` (`store_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服会话表';

CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `session_id` BIGINT NOT NULL,
  `sender_type` TINYINT NOT NULL COMMENT '0-用户 1-客服',
  `sender_id` BIGINT NOT NULL,
  `content` TEXT,
  `msg_type` TINYINT DEFAULT 0 COMMENT '0-文本 1-图片',
  `is_read` TINYINT DEFAULT 0,
  `create_time` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服消息表';

-- 4. 统计 / 优惠券下单所需字段（幂等，可重复执行）
SET @schema := DATABASE();

SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'user' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `user` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "user.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `orders` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "orders.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'coupon_id';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `orders` ADD COLUMN `coupon_id` BIGINT DEFAULT NULL COMMENT ''用户优惠券ID'';', 'SELECT "orders.coupon_id exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
