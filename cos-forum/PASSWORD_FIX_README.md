# 密码登录问题修复指南

## 问题描述
如果使用测试数据登录时提示"password incorrect"，可能是BCrypt哈希值不正确。

## 解决方案

### 方案1：使用修复SQL脚本（推荐）

执行 `fix-password.sql` 脚本：

```sql
source fix-password.sql;
```

或者直接执行：

```sql
UPDATE user SET password_hash = '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe' 
WHERE username IN ('admin', 'moderator', 'user1', 'user2', 'user3', 'user4', 'user5');
```

### 方案2：生成新的密码哈希

1. 运行 `PasswordHashGenerator.java`：
   ```bash
   cd cos-forum/src/main/java/com/cosforum/util
   javac -cp "path/to/spring-security-crypto.jar" PasswordHashGenerator.java
   java -cp ".:path/to/spring-security-crypto.jar" PasswordHashGenerator
   ```

2. 或者在IDEA中直接运行 `PasswordHashGenerator` 的main方法

3. 复制生成的哈希值，更新数据库：
   ```sql
   UPDATE user SET password_hash = '生成的哈希值' WHERE username = 'admin';
   ```

### 方案3：通过注册功能创建管理员

1. 使用注册功能创建一个新账号（密码：123456）
2. 在数据库中手动将该用户的角色设置为ADMIN：
   ```sql
   -- 假设新注册的用户ID是8
   INSERT INTO user_role (user_id, role_id, created_at) 
   VALUES (8, (SELECT id FROM role WHERE code = 'ADMIN'), NOW(3));
   ```

## 验证步骤

1. 确保 `password_hash` 字段长度足够（至少 VARCHAR(255)）
2. 检查哈希值长度（BCrypt哈希通常是60个字符）
3. 重启后端服务
4. 尝试登录：用户名 `admin`，密码 `123456`

## 常见问题

### Q: 为什么BCrypt哈希值每次生成都不同？
A: BCrypt在哈希时包含随机盐值，所以每次生成的哈希都不同，但都能验证同一个密码。这是正常的安全特性。

### Q: 如何确认哈希值是否正确？
A: 运行 `PasswordHashGenerator.java`，它会生成哈希并验证密码是否匹配。

### Q: 数据库字段长度不够怎么办？
A: 执行以下SQL修改字段长度：
```sql
ALTER TABLE user MODIFY COLUMN password_hash VARCHAR(255) NOT NULL;
```
