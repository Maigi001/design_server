-- 订单超时自动取消与异常订单管理 - 数据库迁移脚本
-- 执行日期: 2026-03-16

-- 1. 为订单表添加新字段
ALTER TABLE `b_order` 
ADD COLUMN `create_time` datetime DEFAULT NULL COMMENT '订单创建时间' AFTER `remark`,
ADD COLUMN `cancel_time` datetime DEFAULT NULL COMMENT '取消时间' AFTER `create_time`,
ADD COLUMN `cancel_type` varchar(20) DEFAULT NULL COMMENT '取消类型: manual-手动取消, timeout-超时取消, system-系统取消' AFTER `cancel_time`,
ADD COLUMN `cancel_reason` varchar(500) DEFAULT NULL COMMENT '取消原因' AFTER `cancel_type`,
ADD COLUMN `expire_time` datetime DEFAULT NULL COMMENT '过期时间(创建时间+30分钟)' AFTER `cancel_reason`;

-- 2. 修改status字段注释，明确状态含义
ALTER TABLE `b_order` 
MODIFY COLUMN `status` varchar(20) DEFAULT '1' COMMENT '订单状态: 1-待支付, 2-已支付, 3-手动取消, 4-超时取消';

-- 3. 为查询优化添加索引
ALTER TABLE `b_order` 
ADD INDEX `idx_status` (`status`),
ADD INDEX `idx_create_time` (`create_time`),
ADD INDEX `idx_expire_time` (`expire_time`),
ADD INDEX `idx_cancel_type` (`cancel_type`);

-- 4. 更新现有订单数据，设置create_time和expire_time
-- 如果orderTime字段有值，使用orderTime作为create_time
UPDATE `b_order` 
SET `create_time` = STR_TO_DATE(`order_time`, '%Y-%m-%d %H:%i:%s')
WHERE `order_time` IS NOT NULL AND `order_time` != '';

-- 设置expire_time为create_time + 30分钟
UPDATE `b_order` 
SET `expire_time` = DATE_ADD(`create_time`, INTERVAL 30 MINUTE)
WHERE `create_time` IS NOT NULL;

-- 5. 将现有的取消订单(status=7)统一改为手动取消(status=3)
UPDATE `b_order` 
SET `status` = '3',
    `cancel_type` = 'manual',
    `cancel_reason` = '历史订单-手动取消',
    `cancel_time` = `create_time`
WHERE `status` = '7';

-- 6. 创建订单超时日志表(可选，用于记录超时取消的详细日志)
CREATE TABLE IF NOT EXISTS `b_order_timeout_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `order_number` varchar(100) DEFAULT NULL COMMENT '订单编号',
  `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
  `thing_id` varchar(20) DEFAULT NULL COMMENT '服务ID',
  `create_time` datetime DEFAULT NULL COMMENT '订单创建时间',
  `expire_time` datetime DEFAULT NULL COMMENT '订单过期时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '实际取消时间',
  `timeout_minutes` int(11) DEFAULT NULL COMMENT '超时分钟数',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_cancel_time` (`cancel_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单超时取消日志表';

-- 执行完成提示
SELECT '数据库迁移脚本执行完成！' AS message;
