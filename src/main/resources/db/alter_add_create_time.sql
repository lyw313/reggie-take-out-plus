-- Safe ALTER script: add create_time columns if they do not exist
-- This script uses INFORMATION_SCHEMA to conditionally add columns.
-- Run as a single script in MySQL (client will execute statements sequentially).

-- Add create_time to `user`
SET @schema := DATABASE();
SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'user' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `user` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "user.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Add create_time to `orders`
SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `orders` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "orders.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Add create_time to `order_detail`
SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'order_detail' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `order_detail` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "order_detail.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Add create_time to `dish`
SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'dish' AND COLUMN_NAME = 'create_time';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `dish` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP;', 'SELECT "dish.create_time exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Add coupon_id to `orders` (用户优惠券记录ID，可为null表示未使用优惠券)
SELECT COUNT(*) INTO @cnt FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'coupon_id';
SET @sql = IF(@cnt = 0, 'ALTER TABLE `orders` ADD COLUMN `coupon_id` BIGINT DEFAULT NULL COMMENT ''用户优惠券ID'';', 'SELECT "orders.coupon_id exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- End of alter script


