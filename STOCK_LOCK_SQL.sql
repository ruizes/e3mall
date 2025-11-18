-- 库存锁定表
CREATE TABLE `tb_stock_lock` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `lock_id` bigint(20) NOT NULL COMMENT '锁定ID',
  `item_id` bigint(20) NOT NULL COMMENT '商品ID',
  `num` int(10) NOT NULL COMMENT '锁定数量',
  `warehouse_id` bigint(20) DEFAULT NULL COMMENT '仓库ID',
  `store_id` bigint(20) DEFAULT NULL COMMENT '门店ID',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1-锁定，2-已释放，3-已确认',
  `created` datetime NOT NULL,
  `updated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `lock_id` (`lock_id`),
  KEY `item_id` (`item_id`),
  KEY `status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='库存锁定表';
