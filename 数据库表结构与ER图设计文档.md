# 家政服务系统数据库表结构与ER图设计文档

## 一、数据库概览

数据库名称：`java_jiazheng2`
表总数：20张
核心业务表：用户、家政服务、订单、评论等

---

## 二、表结构详细说明

### 1. 用户相关表

#### 1.1 b_user (用户表)
**表说明**：存储系统所有用户信息，包括普通用户、家政服务人员和管理员

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| username | VARCHAR | 用户名 | |
| password | VARCHAR | 密码 | |
| nickname | VARCHAR | 昵称 | |
| mobile | VARCHAR | 手机号 | |
| email | VARCHAR | 邮箱 | |
| description | TEXT | 个人描述 | |
| role | VARCHAR | 角色(1-普通用户, 2-演示用户, 3-管理员, 4-家政服务人员) | |
| status | VARCHAR | 状态 | |
| score | VARCHAR | 积分 | |
| avatar | VARCHAR | 头像 | |
| token | VARCHAR | 登录令牌 | |
| create_time | VARCHAR(30) | 创建时间 | |
| push_email | VARCHAR | 推送邮箱 | |
| push_switch | VARCHAR | 推送开关 | |

**索引**：
- PRIMARY KEY (id)

---

#### 1.2 b_address (地址表)
**表说明**：存储用户的收货地址信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| name | VARCHAR | 收货人姓名 | |
| mobile | VARCHAR | 联系电话 | |
| description | TEXT | 详细地址 | |
| def | VARCHAR | 是否默认地址 | |
| create_time | VARCHAR(30) | 创建时间 | |
| user_id | VARCHAR | 用户ID | FK -> b_user.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)

**外键关系**：
- user_id -> b_user.id (多对一)

---

### 2. 家政服务相关表

#### 2.1 b_thing (家政服务表)
**表说明**：存储家政服务项目的详细信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| title | VARCHAR(200) | 服务标题 | |
| cover | VARCHAR | 封面图片 | |
| description | TEXT | 服务描述 | |
| price | VARCHAR(20) | 基础价格(元/小时) | |
| weekend_price | VARCHAR(20) | 周末价格(元/小时) | |
| holiday_price | VARCHAR(20) | 节假日价格(元/小时) | |
| status | VARCHAR(10) | 状态(0-上架, 1-下架) | |
| offline_type | VARCHAR(20) | 下架类型(clear-库存清零, manual-手动停售) | |
| offline_reason | TEXT | 下架原因 | |
| offline_time | VARCHAR(30) | 下架时间 | |
| create_time | VARCHAR(30) | 创建时间 | |
| score | VARCHAR | 评分 | |
| mobile | VARCHAR | 联系电话 | |
| age | VARCHAR | 年龄 | |
| sex | VARCHAR | 性别 | |
| location | VARCHAR | 所在地区 | |
| pv | VARCHAR | 浏览量 | |
| recommend_count | VARCHAR | 推荐数 | |
| wish_count | VARCHAR | 心愿单数量 | |
| collect_count | VARCHAR | 收藏数量 | |
| level | VARCHAR(20) | 等级(初级、中级、高级、金牌) | DEFAULT '初级' |
| good_rating | VARCHAR(20) | 好评率 | DEFAULT '0%' |
| service_status | VARCHAR(10) | 服务状态(0-空闲, 1-服务中) | DEFAULT '0' |
| classification_id | BIGINT | 分类ID | FK -> b_classification.id |
| user_id | VARCHAR | 创建用户ID | FK -> b_user.id |
| service_user_id | BIGINT | 关联的家政服务人员ID | FK -> b_user.id |
| service_username | VARCHAR(50) | 家政服务人员用户名 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_classification_id (classification_id)
- INDEX idx_status (status)
- INDEX idx_offline_type (offline_type)
- INDEX idx_service_user_id (service_user_id)

**外键关系**：
- classification_id -> b_classification.id (多对一)
- user_id -> b_user.id (多对一)
- service_user_id -> b_user.id (多对一)

---

#### 2.2 b_classification (分类表)
**表说明**：家政服务的分类信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| title | VARCHAR | 分类名称 | |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)

---

#### 2.3 b_tag (标签表)
**表说明**：家政服务的标签信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| title | VARCHAR | 标签名称 | |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)

---

#### 2.4 b_thing_tag (服务标签关联表)
**表说明**：家政服务与标签的多对多关联表

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| thing_id | BIGINT | 家政服务ID | FK -> b_thing.id |
| tag_id | BIGINT | 标签ID | FK -> b_tag.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_tag_id (tag_id)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- tag_id -> b_tag.id (多对一)

---

#### 2.5 b_thing_operation_log (家政服务操作日志表)
**表说明**：记录家政服务的所有操作历史

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| thing_id | BIGINT | 家政服务ID | FK -> b_thing.id |
| thing_title | VARCHAR(100) | 家政服务名称(冗余) | |
| operation_type | VARCHAR(30) | 操作类型(create、update、delete、online、offline、price_change) | |
| operation_desc | VARCHAR(200) | 操作描述 | |
| operator_id | BIGINT | 操作人ID | FK -> b_user.id |
| operator_name | VARCHAR(50) | 操作人名称 | |
| operate_time | VARCHAR(30) | 操作时间 | |
| operate_ip | VARCHAR(50) | 操作IP地址 | |
| operate_location | VARCHAR(100) | 操作地点 | |
| before_data | TEXT | 变更前数据快照(JSON) | |
| after_data | TEXT | 变更后数据快照(JSON) | |
| remark | TEXT | 备注信息 | |
| create_time | VARCHAR(30) | 记录创建时间 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_operation_type (operation_type)
- INDEX idx_operator_id (operator_id)
- INDEX idx_operate_time (operate_time)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- operator_id -> b_user.id (多对一)

---

### 3. 订单相关表

#### 3.1 b_order (订单表)
**表说明**：存储用户的订单信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| order_number | VARCHAR | 订单编号 | UNIQUE |
| status | VARCHAR | 订单状态 | |
| order_time | VARCHAR(30) | 下单时间 | |
| pay_time | VARCHAR(30) | 支付时间 | |
| thing_id | VARCHAR | 家政服务ID | FK -> b_thing.id |
| user_id | VARCHAR | 用户ID | FK -> b_user.id |
| service_user_id | BIGINT | 家政服务人员ID | FK -> b_user.id |
| service_username | VARCHAR(50) | 家政服务人员用户名 | |
| count | VARCHAR | 数量 | |
| receiver_address | TEXT | 服务地址 | |
| receiver_name | VARCHAR | 联系人姓名 | |
| receiver_phone | VARCHAR | 联系人电话 | |
| remark | TEXT | 备注 | |

**索引**：
- PRIMARY KEY (id)
- UNIQUE INDEX idx_order_number (order_number)
- INDEX idx_user_id (user_id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_service_user_id (service_user_id)
- INDEX idx_status (status)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- user_id -> b_user.id (多对一)
- service_user_id -> b_user.id (多对一)

---

#### 3.2 b_order_notification (订单通知表)
**表说明**：存储发送给家政服务人员的订单通知

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| order_id | BIGINT | 订单ID | FK -> b_order.id |
| service_user_id | BIGINT | 家政服务人员ID | FK -> b_user.id |
| customer_user_id | BIGINT | 客户ID | FK -> b_user.id |
| thing_id | BIGINT | 家政服务ID | FK -> b_thing.id |
| thing_title | VARCHAR(200) | 家政服务标题 | |
| notification_type | VARCHAR(20) | 通知类型(新订单、订单取消、订单完成) | DEFAULT '新订单' |
| status | VARCHAR(20) | 状态(未读、已读) | DEFAULT '未读' |
| content | TEXT | 通知内容 | |
| create_time | VARCHAR(30) | 创建时间 | |
| read_time | VARCHAR(30) | 读取时间 | |
| order_time | VARCHAR(30) | 预约时间 | |
| customer_name | VARCHAR(50) | 客户姓名 | |
| customer_mobile | VARCHAR(20) | 客户手机号 | |
| customer_address | TEXT | 服务地址 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_service_user_id (service_user_id)
- INDEX idx_order_id (order_id)
- INDEX idx_status (status)
- INDEX idx_create_time (create_time)

**外键关系**：
- order_id -> b_order.id (多对一)
- service_user_id -> b_user.id (多对一)
- customer_user_id -> b_user.id (多对一)
- thing_id -> b_thing.id (多对一)

---

#### 3.3 b_service_record (服务记录表)
**表说明**：记录家政人员的服务历史

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| service_user_id | BIGINT | 家政服务人员ID | FK -> b_user.id |
| order_id | BIGINT | 订单ID | FK -> b_order.id |
| thing_id | BIGINT | 家政服务ID | FK -> b_thing.id |
| customer_user_id | BIGINT | 客户ID | FK -> b_user.id |
| service_time | VARCHAR(30) | 服务时间 | |
| complete_time | VARCHAR(30) | 完成时间 | |
| status | VARCHAR(20) | 状态(待服务、服务中、已完成、已取消) | DEFAULT '待服务' |
| remark | TEXT | 备注 | |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_service_user_id (service_user_id)
- INDEX idx_order_id (order_id)
- INDEX idx_status (status)

**外键关系**：
- service_user_id -> b_user.id (多对一)
- order_id -> b_order.id (多对一)
- thing_id -> b_thing.id (多对一)
- customer_user_id -> b_user.id (多对一)

---

### 4. 评论与互动表

#### 4.1 b_comment (评论表)
**表说明**：存储用户对家政服务的评论

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| content | TEXT | 评论内容 | |
| comment_time | VARCHAR(30) | 评论时间 | |
| like_count | VARCHAR | 点赞数 | |
| rating | VARCHAR(10) | 评分(1-5星) | |
| user_id | VARCHAR | 用户ID | FK -> b_user.id |
| thing_id | VARCHAR | 家政服务ID | FK -> b_thing.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_thing_id (thing_id)

**外键关系**：
- user_id -> b_user.id (多对一)
- thing_id -> b_thing.id (多对一)

---

#### 4.2 b_thing_collect (收藏表)
**表说明**：用户收藏的家政服务

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| thing_id | VARCHAR | 家政服务ID | FK -> b_thing.id |
| user_id | VARCHAR | 用户ID | FK -> b_user.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_user_id (user_id)
- UNIQUE INDEX idx_thing_user (thing_id, user_id)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- user_id -> b_user.id (多对一)

---

#### 4.3 b_thing_wish (心愿单表)
**表说明**：用户的心愿单

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| thing_id | VARCHAR | 家政服务ID | FK -> b_thing.id |
| user_id | VARCHAR | 用户ID | FK -> b_user.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_user_id (user_id)
- UNIQUE INDEX idx_thing_user (thing_id, user_id)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- user_id -> b_user.id (多对一)

---

### 5. 晋级管理表

#### 5.1 b_level_application (晋级申请表)
**表说明**：家政服务人员的等级晋升申请

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| thing_id | BIGINT | 家政服务ID | FK -> b_thing.id |
| current_level | VARCHAR(20) | 当前等级 | |
| apply_level | VARCHAR(20) | 申请等级 | |
| apply_reason | TEXT | 申请理由 | |
| status | VARCHAR(20) | 状态(待审核、已通过、已拒绝) | DEFAULT '待审核' |
| apply_time | VARCHAR(30) | 申请时间 | |
| review_time | VARCHAR(30) | 审核时间 | |
| review_remark | TEXT | 审核备注 | |
| reviewer_id | VARCHAR(20) | 审核人ID | FK -> b_user.id |
| user_id | VARCHAR(20) | 申请人ID | FK -> b_user.id |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)
- INDEX idx_user_id (user_id)
- INDEX idx_status (status)

**外键关系**：
- thing_id -> b_thing.id (多对一)
- user_id -> b_user.id (多对一)
- reviewer_id -> b_user.id (多对一)

---

### 6. 系统管理表

#### 6.1 b_banner (轮播图表)
**表说明**：首页轮播图配置

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| image | VARCHAR | 图片路径 | |
| thing_id | BIGINT | 关联家政服务ID | FK -> b_thing.id |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_thing_id (thing_id)

**外键关系**：
- thing_id -> b_thing.id (多对一，可为空)

---

#### 6.2 b_ad (广告表)
**表说明**：系统广告配置

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| image | VARCHAR | 广告图片 | |
| link | VARCHAR | 跳转链接 | |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)

---

#### 6.3 b_notice (公告表)
**表说明**：系统公告信息

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| title | VARCHAR | 公告标题 | |
| content | TEXT | 公告内容 | |
| create_time | VARCHAR(30) | 创建时间 | |

**索引**：
- PRIMARY KEY (id)

---

#### 6.4 b_op_log (操作日志表)
**表说明**：系统操作日志

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| re_ip | VARCHAR | 请求IP | |
| re_time | VARCHAR(30) | 请求时间 | |
| re_ua | TEXT | 用户代理 | |
| re_url | VARCHAR | 请求URL | |
| re_method | VARCHAR | 请求方法 | |
| re_content | TEXT | 请求内容 | |
| access_time | VARCHAR(30) | 访问时间 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_re_time (re_time)

---

#### 6.5 b_error_log (错误日志表)
**表说明**：系统错误日志

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | PK, AUTO_INCREMENT |
| ip | VARCHAR | IP地址 | |
| url | VARCHAR | 请求URL | |
| method | VARCHAR | 请求方法 | |
| content | TEXT | 错误内容 | |
| log_time | VARCHAR(30) | 日志时间 | |

**索引**：
- PRIMARY KEY (id)
- INDEX idx_log_time (log_time)

---

## 三、表关系总结

### 3.1 核心实体关系

```
b_user (用户表)
  ├─ 1:N → b_address (地址表)
  ├─ 1:N → b_thing (家政服务表) [作为创建者]
  ├─ 1:N → b_thing (家政服务表) [作为服务人员]
  ├─ 1:N → b_order (订单表) [作为客户]
  ├─ 1:N → b_order (订单表) [作为服务人员]
  ├─ 1:N → b_comment (评论表)
  ├─ 1:N → b_thing_collect (收藏表)
  ├─ 1:N → b_thing_wish (心愿单表)
  ├─ 1:N → b_level_application (晋级申请表) [作为申请人]
  ├─ 1:N → b_level_application (晋级申请表) [作为审核人]
  ├─ 1:N → b_order_notification (订单通知表) [作为服务人员]
  ├─ 1:N → b_order_notification (订单通知表) [作为客户]
  ├─ 1:N → b_service_record (服务记录表) [作为服务人员]
  └─ 1:N → b_service_record (服务记录表) [作为客户]

b_thing (家政服务表)
  ├─ N:1 → b_classification (分类表)
  ├─ N:1 → b_user (用户表) [创建者]
  ├─ N:1 → b_user (用户表) [服务人员]
  ├─ N:M → b_tag (标签表) [通过 b_thing_tag]
  ├─ 1:N → b_order (订单表)
  ├─ 1:N → b_comment (评论表)
  ├─ 1:N → b_thing_collect (收藏表)
  ├─ 1:N → b_thing_wish (心愿单表)
  ├─ 1:N → b_level_application (晋级申请表)
  ├─ 1:N → b_thing_operation_log (操作日志表)
  ├─ 1:N → b_order_notification (订单通知表)
  ├─ 1:N → b_service_record (服务记录表)
  └─ 1:N → b_banner (轮播图表)

b_order (订单表)
  ├─ N:1 → b_user (用户表) [客户]
  ├─ N:1 → b_user (用户表) [服务人员]
  ├─ N:1 → b_thing (家政服务表)
  ├─ 1:N → b_order_notification (订单通知表)
  └─ 1:N → b_service_record (服务记录表)

b_classification (分类表)
  └─ 1:N → b_thing (家政服务表)

b_tag (标签表)
  └─ N:M → b_thing (家政服务表) [通过 b_thing_tag]
```

### 3.2 关联表

- **b_thing_tag**: 家政服务与标签的多对多关联表
  - thing_id → b_thing.id
  - tag_id → b_tag.id

### 3.3 日志与记录表

- **b_thing_operation_log**: 家政服务操作日志
- **b_service_record**: 服务记录
- **b_order_notification**: 订单通知
- **b_op_log**: 系统操作日志
- **b_error_log**: 系统错误日志

### 3.4 系统配置表

- **b_banner**: 轮播图配置
- **b_ad**: 广告配置
- **b_notice**: 公告配置

---

## 四、ER图绘制要点

### 4.1 核心实体（强实体）
1. **b_user** - 用户实体（中心实体）
2. **b_thing** - 家政服务实体（核心业务实体）
3. **b_order** - 订单实体（核心业务实体）
4. **b_classification** - 分类实体
5. **b_tag** - 标签实体

### 4.2 弱实体
1. **b_address** - 依赖于用户
2. **b_comment** - 依赖于用户和家政服务
3. **b_thing_collect** - 依赖于用户和家政服务
4. **b_thing_wish** - 依赖于用户和家政服务
5. **b_level_application** - 依赖于用户和家政服务
6. **b_order_notification** - 依赖于订单
7. **b_service_record** - 依赖于订单

### 4.3 关键关系

#### 一对多关系 (1:N)
- 用户 → 地址
- 用户 → 订单（作为客户）
- 用户 → 订单（作为服务人员）
- 用户 → 评论
- 用户 → 收藏
- 分类 → 家政服务
- 家政服务 → 订单
- 家政服务 → 评论
- 订单 → 订单通知
- 订单 → 服务记录

#### 多对多关系 (M:N)
- 家政服务 ←→ 标签（通过 b_thing_tag 关联表）

#### 自关联关系
- b_user 表中的 service_user_id 字段关联到同表的 id（家政服务人员也是用户）

### 4.4 特殊字段说明

#### 价格体系
- price: 基础价格
- weekend_price: 周末价格
- holiday_price: 节假日价格

#### 等级体系
- level: 初级、中级、高级、金牌
- good_rating: 好评率
- rating: 评分(1-5星)

#### 状态字段
- status: 各表都有状态字段，含义根据业务不同
- service_status: 服务状态(0-空闲, 1-服务中)
- offline_type: 下架类型

---

## 五、绘制建议

### 5.1 推荐的ER图工具
- **在线工具**: draw.io, Lucidchart, dbdiagram.io
- **桌面工具**: MySQL Workbench, PowerDesigner, Navicat
- **专业工具**: ERwin, Enterprise Architect

### 5.2 绘制步骤
1. **第一层**: 绘制核心实体（用户、家政服务、订单）
2. **第二层**: 添加分类、标签等支撑实体
3. **第三层**: 添加关联表和弱实体
4. **第四层**: 添加日志和配置表
5. **最后**: 标注所有外键关系和基数

### 5.3 图例说明
- 矩形: 实体
- 菱形: 关系
- 椭圆: 属性
- 下划线: 主键
- 虚线: 弱实体关联
- 1, N, M: 基数标注

---

## 六、数据库设计特点

### 6.1 优点
1. **角色统一管理**: 所有用户（普通用户、家政人员、管理员）都在 b_user 表中，通过 role 字段区分
2. **价格灵活**: 支持基础价、周末价、节假日价三档价格
3. **等级体系**: 完整的晋级申请和审核流程
4. **日志完善**: 操作日志、错误日志、服务日志齐全
5. **通知机制**: 订单通知表支持实时消息推送

### 6.2 可优化点
1. 部分字段使用 VARCHAR 存储数值（如 price, score），建议改为 DECIMAL 或 INT
2. 时间字段使用 VARCHAR(30)，建议改为 DATETIME 或 TIMESTAMP
3. 可考虑添加软删除字段（deleted_at）
4. 可添加更新时间字段（update_time）
5. 某些冗余字段可通过视图或查询优化减少

---

## 七、表依赖顺序（创建顺序）

建议按以下顺序创建表：

1. **独立表**（无外键依赖）
   - b_user
   - b_classification
   - b_tag
   - b_notice
   - b_ad
   - b_op_log
   - b_error_log

2. **一级依赖表**
   - b_address (依赖 b_user)
   - b_thing (依赖 b_user, b_classification)

3. **二级依赖表**
   - b_thing_tag (依赖 b_thing, b_tag)
   - b_order (依赖 b_user, b_thing)
   - b_comment (依赖 b_user, b_thing)
   - b_thing_collect (依赖 b_user, b_thing)
   - b_thing_wish (依赖 b_user, b_thing)
   - b_level_application (依赖 b_user, b_thing)
   - b_thing_operation_log (依赖 b_user, b_thing)
   - b_banner (依赖 b_thing)

4. **三级依赖表**
   - b_order_notification (依赖 b_order, b_user, b_thing)
   - b_service_record (依赖 b_order, b_user, b_thing)

---

## 八、索引策略总结

### 8.1 主键索引
所有表都有自增主键 id

### 8.2 外键索引
- 所有外键字段都建立了索引
- 例如: user_id, thing_id, order_id, classification_id 等

### 8.3 业务索引
- status 字段（多表）
- create_time 字段（日志表）
- order_number（订单表，唯一索引）

### 8.4 复合索引建议
- (thing_id, user_id) - 收藏表、心愿单表
- (service_user_id, status) - 订单通知表
- (thing_id, operation_type) - 操作日志表

---

**文档版本**: v1.0  
**生成时间**: 2026-03-16  
**数据库版本**: MySQL 5.7+  
**字符集**: utf8mb4
