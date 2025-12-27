-- 家政管理价格档位与下架功能 - 数据库更新脚本
-- 执行前请备份数据库!

-- 1. 为家政服务表(b_thing)添加价格相关字段
ALTER TABLE b_thing ADD COLUMN weekend_price VARCHAR(20) DEFAULT NULL COMMENT '周末价格(元/小时)';
ALTER TABLE b_thing ADD COLUMN holiday_price VARCHAR(20) DEFAULT NULL COMMENT '节假日价格(元/小时)';

-- 2. 为家政服务表(b_thing)添加下架相关字段
ALTER TABLE b_thing ADD COLUMN offline_type VARCHAR(20) DEFAULT NULL COMMENT '下架类型:clear-库存清零,manual-手动停售';
ALTER TABLE b_thing ADD COLUMN offline_reason TEXT DEFAULT NULL COMMENT '下架原因(手动停售时必填)';
ALTER TABLE b_thing ADD COLUMN offline_time VARCHAR(30) DEFAULT NULL COMMENT '下架时间';

-- 3. 创建家政操作日志表
CREATE TABLE IF NOT EXISTS b_thing_operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  thing_id BIGINT NOT NULL COMMENT '家政服务ID',
  thing_title VARCHAR(100) DEFAULT NULL COMMENT '家政服务名称(冗余字段,便于查询)',
  operation_type VARCHAR(30) NOT NULL COMMENT '操作类型:create-新增,update-修改,delete-删除,online-上架,offline-下架,price_change-价格变更',
  operation_desc VARCHAR(200) DEFAULT NULL COMMENT '操作描述',
  operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
  operator_name VARCHAR(50) DEFAULT NULL COMMENT '操作人名称',
  operate_time VARCHAR(30) NOT NULL COMMENT '操作时间',
  operate_ip VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
  operate_location VARCHAR(100) DEFAULT NULL COMMENT '操作地点(根据IP解析)',
  before_data TEXT DEFAULT NULL COMMENT '变更前的数据快照(JSON格式)',
  after_data TEXT DEFAULT NULL COMMENT '变更后的数据快照(JSON格式)',
  remark TEXT DEFAULT NULL COMMENT '备注信息',
  create_time VARCHAR(30) NOT NULL COMMENT '记录创建时间',
  INDEX idx_thing_id (thing_id),
  INDEX idx_operation_type (operation_type),
  INDEX idx_operator_id (operator_id),
  INDEX idx_operate_time (operate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家政服务操作日志表';

-- 4. 添加索引以优化查询性能
CREATE INDEX idx_status ON b_thing(status);
CREATE INDEX idx_offline_type ON b_thing(offline_type);

-- 5. 数据迁移:为现有家政服务设置默认的周末价格和节假日价格
UPDATE b_thing
SET
  weekend_price = price,
  holiday_price = price
WHERE
  weekend_price IS NULL
  OR holiday_price IS NULL;

-- 6. 数据迁移:为现有的下架服务设置默认下架类型
UPDATE b_thing
SET
  offline_type = 'manual',
  offline_reason = '历史数据迁移,具体原因未记录',
  offline_time = NOW()
WHERE
  status = '1'
  AND offline_type IS NULL;

-- 执行完成后,请验证数据一致性
-- SELECT * FROM b_thing LIMIT 10;
-- SELECT * FROM b_thing_operation_log LIMIT 10;