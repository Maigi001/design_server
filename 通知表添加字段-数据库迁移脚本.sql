-- 为订单通知表添加appointmentTime和remark字段

USE java_jiazheng2;

-- 1. 添加appointmentTime字段（上门时间）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_order_notification' 
AND COLUMN_NAME = 'appointment_time';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_order_notification ADD COLUMN appointment_time VARCHAR(30) COMMENT ''上门时间'' AFTER order_time',
    'SELECT ''Column appointment_time already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 添加remark字段（备注）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_order_notification' 
AND COLUMN_NAME = 'remark';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_order_notification ADD COLUMN remark TEXT COMMENT ''订单备注'' AFTER customer_address',
    'SELECT ''Column remark already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT 'Notification table fields added successfully!' AS result;
