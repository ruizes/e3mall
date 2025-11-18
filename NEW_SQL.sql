-- 多仓库/门店库存表
CREATE TABLE `tb_stock` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `item_id` bigint(20) NOT NULL COMMENT '商品ID',
  `warehouse_id` bigint(20) NOT NULL COMMENT '仓库ID',
  `store_id` bigint(20) DEFAULT NULL COMMENT '门店ID（可为空，表示仓库）',
  `stock_num` int(10) NOT NULL COMMENT '库存数量',
  `locked_num` int(10) NOT NULL DEFAULT '0' COMMENT '锁定库存数量',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-正常，2-禁用',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `item_id` (`item_id`),
  KEY `warehouse_id` (`warehouse_id`),
  KEY `store_id` (`store_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='多仓库/门店库存表';

-- 仓库表
CREATE TABLE `tb_warehouse` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '仓库名称',
  `address` varchar(200) NOT NULL COMMENT '仓库地址',
  `contact` varchar(20) NOT NULL COMMENT '联系人',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-正常，2-禁用',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='仓库表';

-- 门店表
CREATE TABLE `tb_store` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '门店名称',
  `address` varchar(200) NOT NULL COMMENT '门店地址',
  `contact` varchar(20) NOT NULL COMMENT '联系人',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-正常，2-禁用',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='门店表';

-- 物流商配置表
CREATE TABLE `tb_logistics_provider` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '物流商名称',
  `code` varchar(20) NOT NULL COMMENT '物流商编码',
  `api_url` varchar(100) NOT NULL COMMENT 'API地址',
  `app_key` varchar(50) NOT NULL COMMENT 'API密钥',
  `app_secret` varchar(50) NOT NULL COMMENT 'API密钥',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-启用，2-禁用',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='物流商配置表';

-- 物流模板表
CREATE TABLE `tb_logistics_template` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '模板名称',
  `provider_id` bigint(20) NOT NULL COMMENT '物流商ID',
  `start_weight` decimal(10,2) NOT NULL COMMENT '首重(kg)',
  `start_fee` decimal(10,2) NOT NULL COMMENT '首费(元)',
  `add_weight` decimal(10,2) NOT NULL COMMENT '续重(kg)',
  `add_fee` decimal(10,2) NOT NULL COMMENT '续费(元)',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-启用，2-禁用',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `provider_id` (`provider_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='物流模板表';

-- 用户行为表
CREATE TABLE `tb_user_behavior` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `behavior_type` varchar(20) NOT NULL COMMENT '行为类型：browse-浏览，collect-收藏，add_cart-加入购物车，order-下单，pay-支付',
  `item_id` bigint(20) DEFAULT NULL COMMENT '商品ID',
  `order_id` varchar(50) DEFAULT NULL COMMENT '订单ID',
  `behavior_time` datetime NOT NULL COMMENT '行为时间',
  `ip` varchar(20) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(200) DEFAULT NULL COMMENT '用户代理',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `behavior_type` (`behavior_type`),
  KEY `behavior_time` (`behavior_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户行为表';

-- 用户画像表
CREATE TABLE `tb_user_profile` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `gender` tinyint(4) DEFAULT NULL COMMENT '性别：1-男，2-女，0-未知',
  `age` int(3) DEFAULT NULL COMMENT '年龄',
  `preferred_category` varchar(100) DEFAULT NULL COMMENT '偏好商品类目',
  `consumption_level` varchar(20) DEFAULT NULL COMMENT '消费等级：low-低，medium-中，high-高',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `login_count` int(10) DEFAULT '0' COMMENT '登录次数',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户画像表';

-- 优惠券表
CREATE TABLE `tb_coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '优惠券名称',
  `type` varchar(20) NOT NULL COMMENT '类型：cash-现金券，discount-折扣券',
  `value` decimal(10,2) NOT NULL COMMENT '优惠券价值',
  `min_amount` decimal(10,2) NOT NULL COMMENT '最低使用金额',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `total_num` int(10) NOT NULL COMMENT '总数量',
  `used_num` int(10) NOT NULL DEFAULT '0' COMMENT '已使用数量',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-可用，2-过期，3-已用完',
  `created` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE `tb_user_coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `coupon_id` bigint(20) NOT NULL COMMENT '优惠券ID',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-未使用，2-已使用，3-已过期',
  `obtain_time` datetime NOT NULL COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户优惠券表';