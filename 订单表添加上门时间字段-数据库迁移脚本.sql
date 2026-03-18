-- 订单表添加上门时间和金额字段 - 数据库迁移脚本
-- 执行日期: 2026-03-18
-- 说明: 为订单表添加appointmentTime和amount字段

-- 1. 为订单表添加上门时间字段
ALTER TABLE `b_order` 
ADD COLUMN `appointment_time` VARCHAR(30) DEFAULT NULL COMMENT '上门时间(客户预约的服务时间)' AFTER `expire_time`;

-- 2. 为订单表添加订单金额字段
ALTER TABLE `b_order` 
ADD COLUMN `amount` DECIMAL(10,2) DEFAULT NULL COMMENT '订单金额(元)' AFTER `appointment_time`;

-- 3. 为查询优化添加索引（可选）
ALTER TABLE `b_order` 
ADD INDEX `idx_appointment_time` (`appointment_time`);

-- 执行完成提示
SELECT '订单表添加上门时间和金额字段完成！' AS message;
