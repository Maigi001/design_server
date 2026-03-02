# 注册接口 role 参数后端需求文档

## 问题描述

当前注册接口 `/api/user/userRegister` 没有接收和处理前端传递的 `role` 参数，导致所有新注册的用户角色都默认为 `1`（普通用户），无法注册家政服务人员账号。

## 前端已实现功能

### 1. 注册页面角色选择

文件：`src/views/index/register.vue`

前端已实现角色选择 UI：

- 普通用户
- 家政人员

### 2. 角色参数传递

在注册请求中，前端已正确传递 `role` 参数：

```javascript
const handleRegister = () => {
  // 根据选择的角色设置role参数
  const roleValue = tData.selectedRole === 'service' ? '4' : '1';

  userRegisterApi({
    username: tData.loginForm.username,
    password: tData.loginForm.password,
    rePassword: tData.loginForm.repassword,
    role: roleValue, // ✅ 已传递role参数
  })
    .then((res) => {
      message.success('注册成功！');
      router.push({ name: 'login' });
    })
    .catch((err) => {
      message.error(err.msg || '注册失败');
    });
};
```

## 后端需要修改的内容

### 接口信息

- **接口路径**: `/api/user/userRegister`
- **请求方式**: POST
- **Content-Type**: `multipart/form-data`

### 请求参数（需要添加 role 字段）

| 参数名     | 类型       | 必填   | 说明                                         |
| ---------- | ---------- | ------ | -------------------------------------------- |
| username   | String     | 是     | 用户邮箱                                     |
| password   | String     | 是     | 密码                                         |
| rePassword | String     | 是     | 确认密码                                     |
| **role**   | **String** | **是** | **用户角色：'1'-普通用户，'4'-家政服务人员** |

### 角色值定义

```java
// 角色枚举或常量定义
public static final String ROLE_USER = "1";         // 普通用户
public static final String ROLE_DEMO = "2";         // 演示账号
public static final String ROLE_ADMIN = "3";        // 管理员
public static final String ROLE_SERVICE = "4";      // 家政服务人员
```

### 后端实现要求

#### 1. 接收 role 参数

在注册接口的 Controller 中接收 `role` 参数：

```java
@PostMapping("/userRegister")
public Result userRegister(
    @RequestParam("username") String username,
    @RequestParam("password") String password,
    @RequestParam("rePassword") String rePassword,
    @RequestParam("role") String role  // 新增：接收角色参数
) {
    // 处理注册逻辑
}
```

#### 2. 验证 role 参数

添加角色参数验证：

```java
// 验证role参数是否合法
if (role == null || role.isEmpty()) {
    return Result.error("角色参数不能为空");
}

// 验证role值是否有效（只允许注册普通用户和家政人员）
if (!role.equals("1") && !role.equals("4")) {
    return Result.error("无效的角色类型");
}
```

#### 3. 保存用户时设置 role

在创建用户对象并保存到数据库时，需要设置 role 字段：

```java
User user = new User();
user.setUsername(username);
user.setPassword(encryptedPassword);  // 加密后的密码
user.setRole(role);  // ✅ 设置用户角色
user.setCreateTime(new Date());
// ... 其他字段设置

userService.save(user);
```

#### 4. 返回值包含 role 信息

虽然注册接口通常不需要返回用户信息，但建议在成功响应中包含注册成功的角色信息：

```java
Map<String, Object> resultData = new HashMap<>();
resultData.put("message", "注册成功");
resultData.put("role", role);

return Result.success(resultData);
```

### 完整示例代码（伪代码）

```java
@PostMapping("/userRegister")
public Result userRegister(
    @RequestParam("username") String username,
    @RequestParam("password") String password,
    @RequestParam("rePassword") String rePassword,
    @RequestParam("role") String role
) {
    try {
        // 1. 参数验证
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password) ||
            StringUtils.isEmpty(rePassword) || StringUtils.isEmpty(role)) {
            return Result.error("参数不能为空");
        }

        // 2. 验证两次密码是否一致
        if (!password.equals(rePassword)) {
            return Result.error("两次密码不一致");
        }

        // 3. 验证角色参数（只允许注册普通用户和家政人员）
        if (!role.equals("1") && !role.equals("4")) {
            return Result.error("无效的角色类型");
        }

        // 4. 检查用户名是否已存在
        User existUser = userService.findByUsername(username);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        // 5. 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));  // 加密密码
        user.setRole(role);  // ✅ 设置角色
        user.setCreateTime(new Date());
        user.setStatus("1");  // 默认状态：正常

        // 6. 保存用户
        userService.save(user);

        // 7. 返回成功响应
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("message", "注册成功");
        resultData.put("role", role);

        return Result.success(resultData);

    } catch (Exception e) {
        log.error("用户注册失败", e);
        return Result.error("注册失败：" + e.getMessage());
    }
}
```

## 数据库表结构

确保 `user` 表包含 `role` 字段：

```sql
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(100) NOT NULL COMMENT '用户名/邮箱',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(2) DEFAULT '1' COMMENT '角色：1-普通用户，2-演示账号，3-管理员，4-家政服务人员',
  `status` varchar(2) DEFAULT '1' COMMENT '状态：1-正常，0-禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

## 安全性考虑

### 1. 角色权限限制

- 只允许通过注册接口创建**普通用户（role=1）**和**家政服务人员（role=4）**
- 管理员账号（role=3）不允许通过注册接口创建，需要通过后台管理系统创建
- 演示账号（role=2）不允许通过注册接口创建

### 2. 参数验证

```java
// 严格验证role参数，防止越权注册
private static final Set<String> ALLOWED_REGISTER_ROLES = new HashSet<>(Arrays.asList("1", "4"));

if (!ALLOWED_REGISTER_ROLES.contains(role)) {
    return Result.error("无效的角色类型");
}
```

### 3. 家政人员注册审核（可选）

如果需要对家政服务人员进行审核，可以考虑：

- 家政人员注册后，初始状态设为"待审核"
- 管理员审核通过后才能登录
- 在 user 表添加 `audit_status` 字段

```java
if (role.equals("4")) {
    user.setAuditStatus("0");  // 待审核
    user.setStatus("0");        // 禁用状态
}
```

## 测试用例

### 1. 注册普通用户

**请求参数：**

```
username: test@example.com
password: 123456
rePassword: 123456
role: 1
```

**预期结果：**

- 返回成功
- 数据库中用户 role 字段为 "1"

### 2. 注册家政服务人员

**请求参数：**

```
username: service@example.com
password: 123456
rePassword: 123456
role: 4
```

**预期结果：**

- 返回成功
- 数据库中用户 role 字段为 "4"
- 该用户登录后能访问家政人员工作空间

### 3. 非法角色注册

**请求参数：**

```
username: admin@example.com
password: 123456
rePassword: 123456
role: 3  // 尝试注册管理员
```

**预期结果：**

- 返回错误："无效的角色类型"
- 数据库中不应创建该用户

## 登录接口验证

注册完成后，确保登录接口 `/api/user/userLogin` 返回的用户信息中包含 `role` 字段：

```java
@PostMapping("/userLogin")
public Result userLogin(
    @RequestParam("username") String username,
    @RequestParam("password") String password
) {
    // ... 验证逻辑

    // 返回用户信息（必须包含role字段）
    Map<String, Object> userData = new HashMap<>();
    userData.put("id", user.getId());
    userData.put("username", user.getUsername());
    userData.put("token", token);
    userData.put("role", user.getRole());  // ✅ 返回角色信息

    return Result.success(userData);
}
```

## 完整流程验证

1. **注册家政服务人员**

   - 访问注册页面
   - 选择"家政人员"角色
   - 填写邮箱和密码
   - 提交注册
   - 验证数据库中用户 role=4

2. **登录验证**

   - 使用注册的家政人员账号登录
   - 选择"家政人员"入口
   - 验证是否跳转到 `/houseWorking` 页面
   - 验证是否能看到"预约通知"和"我的订单"菜单

3. **权限验证**
   - 验证普通用户无法访问家政人员工作空间
   - 验证家政人员无法访问管理员后台

## 总结

前端已完成所有开发工作，只需后端修改 `/api/user/userRegister` 接口：

1. ✅ 接收 `role` 参数
2. ✅ 验证 `role` 参数（仅允许 1 和 4）
3. ✅ 保存用户时设置 `role` 字段
4. ✅ 确保登录接口返回 `role` 信息

修改完成后，即可实现家政服务人员的完整注册和登录流程。
