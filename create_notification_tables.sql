-- 创建家政服务人员角色相关表

USE java_jiazheng2;

-- 1. 检查并创建订单通知表
CREATE TABLE IF NOT EXISTS b_order_notification (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    service_user_id BIGINT NOT NULL COMMENT '家政服务人员ID',
    customer_user_id BIGINT NOT NULL COMMENT '客户ID',
    thing_id BIGINT NOT NULL COMMENT '家政服务ID',
    thing_title VARCHAR(200) COMMENT '家政服务标题',
    notification_type VARCHAR(20) DEFAULT '新订单' COMMENT '通知类型: 新订单、订单取消、订单完成',
    status VARCHAR(20) DEFAULT '未读' COMMENT '状态: 未读、已读',
    content TEXT COMMENT '通知内容',
    create_time VARCHAR(30) COMMENT '创建时间',
    read_time VARCHAR(30) COMMENT '读取时间',
    order_time VARCHAR(30) COMMENT '预约时间',
    customer_name VARCHAR(50) COMMENT '客户姓名',
    customer_mobile VARCHAR(20) COMMENT '客户手机号',
    customer_address TEXT COMMENT '服务地址',
    PRIMARY KEY (id),
    INDEX idx_service_user_id (service_user_id),
    INDEX idx_order_id (order_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单通知表';

-- 2. 检查并创建家政人员服务记录表
CREATE TABLE IF NOT EXISTS b_service_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    service_user_id BIGINT NOT NULL COMMENT '家政服务人员ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    thing_id BIGINT NOT NULL COMMENT '家政服务ID',
    customer_user_id BIGINT NOT NULL COMMENT '客户ID',
    service_time VARCHAR(30) COMMENT '服务时间',
    complete_time VARCHAR(30) COMMENT '完成时间',
    status VARCHAR(20) DEFAULT '待服务' COMMENT '状态: 待服务、服务中、已完成、已取消',
    remark TEXT COMMENT '备注',
    create_time VARCHAR(30) COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_service_user_id (service_user_id),
    INDEX idx_order_id (order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家政人员服务记录表';

-- 3. 为b_thing表添加服务人员字段（如果不存在）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_thing' 
AND COLUMN_NAME = 'service_user_id';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_thing ADD COLUMN service_user_id BIGINT COMMENT ''关联的家政服务人员ID'' AFTER user_id',
    'SELECT ''Column service_user_id already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_thing' 
AND COLUMN_NAME = 'service_username';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_thing ADD COLUMN service_username VARCHAR(50) COMMENT ''家政服务人员用户名'' AFTER service_user_id',
    'SELECT ''Column service_username already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 为b_order表添加服务人员字段（如果不存在）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_order' 
AND COLUMN_NAME = 'service_user_id';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_order ADD COLUMN service_user_id BIGINT COMMENT ''家政服务人员ID'' AFTER user_id',
    'SELECT ''Column service_user_id already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_order' 
AND COLUMN_NAME = 'service_username';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE b_order ADD COLUMN service_username VARCHAR(50) COMMENT ''家政服务人员用户名'' AFTER service_user_id',
    'SELECT ''Column service_username already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 为b_thing表添加索引（如果不存在）
SET @index_exists = 0;
SELECT COUNT(*) INTO @index_exists 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_thing' 
AND INDEX_NAME = 'idx_service_user_id';

SET @sql = IF(@index_exists = 0,
    'ALTER TABLE b_thing ADD INDEX idx_service_user_id (service_user_id)',
    'SELECT ''Index idx_service_user_id already exists on b_thing'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. 为b_order表添加索引（如果不存在）
SET @index_exists = 0;
SELECT COUNT(*) INTO @index_exists 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = 'java_jiazheng2' 
AND TABLE_NAME = 'b_order' 
AND INDEX_NAME = 'idx_service_user_id';

SET @sql = IF(@index_exists = 0,
    'ALTER TABLE b_order ADD INDEX idx_service_user_id (service_user_id)',
    'SELECT ''Index idx_service_user_id already exists on b_order'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT 'Database tables and fields created/updated successfully!' AS result;
