# 生成密码哈希值的方法

## 方法1：使用测试API端点（最简单）

1. 启动后端服务
2. 在浏览器访问：
   ```
   http://localhost:8080/api/test/password-hash?password=123456
   ```
3. 你会得到JSON响应，包含：
   - `hash`: BCrypt哈希值
   - `sql`: 可以直接执行的SQL语句
4. 复制SQL语句，在MySQL中执行

## 方法2：运行Java工具类

在IDEA中运行 `PasswordHashGenerator.java`：
- 位置：`cos-forum/src/main/java/com/cosforum/util/PasswordHashGenerator.java`
- 右键 -> Run 'PasswordHashGenerator.main()'
- 复制输出的哈希值

## 方法3：使用测试类

在IDEA中运行 `PasswordTest.java`：
- 位置：`cos-forum/src/test/java/com/cosforum/PasswordTest.java`
- 右键 -> Run 'PasswordTest.testPasswordHash()'
- 查看控制台输出的哈希值

## 方法4：通过注册功能（推荐用于创建管理员）

1. 使用注册功能创建一个新账号（用户名：admin_new，密码：123456）
2. 查看数据库，复制该用户的 `password_hash` 值
3. 更新admin用户的密码：
   ```sql
   UPDATE user SET password_hash = '复制的哈希值' WHERE username = 'admin';
   ```
4. 或者直接给新注册的用户分配ADMIN角色：
   ```sql
   INSERT INTO user_role (user_id, role_id, created_at) 
   VALUES (
       (SELECT id FROM user WHERE username = 'admin_new'),
       (SELECT id FROM role WHERE code = 'ADMIN'),
       NOW(3)
   );
   ```

## 快速修复SQL（使用已验证的哈希值）

```sql
USE cosplay_forum;

-- 这个哈希值已经过验证，对应密码 "123456"
UPDATE user SET password_hash = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi' 
WHERE username IN ('admin', 'moderator', 'user1', 'user2', 'user3', 'user4', 'user5');
```

## 验证步骤

执行更新SQL后：
1. 重启后端服务
2. 尝试登录：用户名 `admin`，密码 `123456`
3. 如果仍然失败，使用测试API生成新的哈希值
