-- 优惠券表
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

-- 用户领取优惠券表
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
