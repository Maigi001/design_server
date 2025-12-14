-- 家政服务晋级系统数据库更新脚本

-- 1. 为评论表添加评分字段
ALTER TABLE b_comment ADD COLUMN rating VARCHAR(10) COMMENT '评分(1-5星)' AFTER like_count;

-- 2. 为家政服务表添加等级、好评率和服务状态字段
ALTER TABLE b_thing ADD COLUMN level VARCHAR(20) DEFAULT '初级' COMMENT '等级:初级、中级、高级、金牌' AFTER collect_count;
ALTER TABLE b_thing ADD COLUMN good_rating VARCHAR(20) DEFAULT '0%' COMMENT '好评率' AFTER level;
ALTER TABLE b_thing ADD COLUMN service_status VARCHAR(10) DEFAULT '0' COMMENT '服务状态:0-空闲,1-服务中' AFTER good_rating;

-- 3. 创建晋级申请表
CREATE TABLE IF NOT EXISTS b_level_application (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    thing_id BIGINT NOT NULL COMMENT '家政服务ID',
    current_level VARCHAR(20) COMMENT '当前等级',
    apply_level VARCHAR(20) NOT NULL COMMENT '申请等级',
    apply_reason TEXT COMMENT '申请理由',
    status VARCHAR(20) DEFAULT '待审核' COMMENT '状态:待审核、已通过、已拒绝',
    apply_time VARCHAR(30) COMMENT '申请时间',
    review_time VARCHAR(30) COMMENT '审核时间',
    review_remark TEXT COMMENT '审核备注',
    reviewer_id VARCHAR(20) COMMENT '审核人ID',
    user_id VARCHAR(20) NOT NULL COMMENT '申请人ID',
    PRIMARY KEY (id),
    INDEX idx_thing_id (thing_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='晋级申请表';

-- 4. 更新现有数据:为所有家政服务设置默认等级
UPDATE b_thing SET level = '初级' WHERE level IS NULL OR level = '';
UPDATE b_thing SET good_rating = '0%' WHERE good_rating IS NULL OR good_rating = '';