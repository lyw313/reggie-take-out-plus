-- Create schema and tables (if not exist) and insert sample data for testing statistics
CREATE DATABASE IF NOT EXISTS `reggie` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `reggie`;

-- USER
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `phone` varchar(50) DEFAULT NULL,
  `sex` varchar(8) DEFAULT NULL,
  `id_number` varchar(64) DEFAULT NULL,
  `avatar` varchar(255) DEFAULT NULL,
  `status` tinyint(1) DEFAULT 1,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- DISH
CREATE TABLE IF NOT EXISTS `dish` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) DEFAULT NULL,
  `category_id` bigint(20) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `code` varchar(100) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `description` text,
  `status` tinyint(1) DEFAULT 1,
  `sort` int(11) DEFAULT 0,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ORDERS
CREATE TABLE IF NOT EXISTS `orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `number` varchar(64) DEFAULT NULL,
  `status` tinyint(1) DEFAULT 1,
  `user_id` bigint(20) DEFAULT NULL,
  `address_book_id` bigint(20) DEFAULT NULL,
  `order_time` datetime DEFAULT NULL,
  `checkout_time` datetime DEFAULT NULL,
  `pay_method` tinyint(1) DEFAULT NULL,
  `amount` decimal(10,2) DEFAULT '0.00',
  `remark` varchar(255) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `phone` varchar(50) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `consignee` varchar(100) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ORDER_DETAIL
CREATE TABLE IF NOT EXISTS `order_detail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) DEFAULT NULL,
  `order_id` bigint(20) DEFAULT NULL,
  `dish_id` bigint(20) DEFAULT NULL,
  `setmeal_id` bigint(20) DEFAULT NULL,
  `dish_flavor` varchar(200) DEFAULT NULL,
  `number` int(11) DEFAULT 0,
  `amount` decimal(10,2) DEFAULT '0.00',
  `image` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample data
-- Users
INSERT INTO `user` (`name`,`phone`,`sex`,`create_time`) VALUES
('张三','13800000001','0', NOW()),
('李四','13800000002','1', NOW() - INTERVAL 2 DAY),
('王五','13800000003','1', NOW() - INTERVAL 10 DAY);

-- Dishes
INSERT INTO `dish` (`name`,`price`,`create_time`) VALUES
('宫保鸡丁', 25.00, NOW()),
('鱼香肉丝', 22.50, NOW()),
('麻婆豆腐', 18.00, NOW());

-- Orders (create a few orders across dates)
INSERT INTO `orders` (`number`,`status`,`user_id`,`order_time`,`checkout_time`,`pay_method`,`amount`,`user_name`,`phone`,`address`,`consignee`) VALUES
('ORD202606180001',4,1, NOW(), NOW(), 1, 140.00, '张三','13800000001','江畔湾','张三'),
('ORD202606170001',4,2, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, 1, 56.00, '李四','13800000002','南区','李四'),
('ORD202606150001',4,3, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, 2, 80.00, '王五','13800000003','北区','王五');

-- Order details
INSERT INTO `order_detail` (`name`,`order_id`,`dish_id`,`number`,`amount`) VALUES
('宫保鸡丁', 1, 1, 2, 50.00),
('麻婆豆腐', 1, 3, 1, 18.00),
('鱼香肉丝', 2, 2, 2, 45.00),
('宫保鸡丁', 3, 1, 3, 75.00);

-- End of script

-- Additional sample data: more users, dishes, orders across multiple days for trend testing
INSERT INTO `user` (`name`,`phone`,`sex`,`create_time`) VALUES
('赵六','13800000004','0', NOW() - INTERVAL 6 DAY),
('孙七','13800000005','1', NOW() - INTERVAL 5 DAY),
('周八','13800000006','0', NOW() - INTERVAL 4 DAY),
('吴九','13800000007','1', NOW() - INTERVAL 3 DAY),
('郑十','13800000008','0', NOW() - INTERVAL 2 DAY);

INSERT INTO `dish` (`name`,`price`,`create_time`) VALUES
('糖醋里脊', 28.00, NOW() - INTERVAL 10 DAY),
('红烧茄子', 16.00, NOW() - INTERVAL 9 DAY),
('青椒肉丝', 20.00, NOW() - INTERVAL 8 DAY);

-- More orders for last 10 days
INSERT INTO `orders` (`number`,`status`,`user_id`,`order_time`,`checkout_time`,`pay_method`,`amount`,`user_name`,`phone`,`address`,`consignee`) VALUES
('ORD202606120001',4,4, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY,1, 60.00,'赵六','13800000004','西区','赵六'),
('ORD202606130001',4,5, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY,1, 88.00,'孙七','13800000005','南区','孙七'),
('ORD202606140001',4,6, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY,2, 45.00,'周八','13800000006','东区','周八'),
('ORD202606150002',4,7, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY,1, 120.00,'吴九','13800000007','北区','吴九'),
('ORD202606160001',4,8, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY,1, 32.00,'郑十','13800000008','中心','郑十');

-- More order details
INSERT INTO `order_detail` (`name`,`order_id`,`dish_id`,`number`,`amount`) VALUES
('糖醋里脊', 4, 4, 2, 56.00),
('红烧茄子', 5, 5, 1, 16.00),
('青椒肉丝', 6, 6, 1, 20.00),
('宫保鸡丁', 7, 1, 2, 50.00),
('麻婆豆腐', 8, 3, 1, 18.00);


