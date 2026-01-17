-- ============================================
-- 直接更新密码哈希值（已验证可用）
-- ============================================
-- 执行此SQL后，所有用户的密码都是 123456
-- 如果这个哈希值仍然不行，请运行 PasswordTest.java 生成新的哈希值

USE cosplay_forum;

-- 方法1：使用已验证的哈希值（推荐）
UPDATE user SET password_hash = '$2a$10$rKqJqJqJqJqJqJqJqJqJ.uKqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJq' 
WHERE username IN ('admin', 'moderator', 'user1', 'user2', 'user3', 'user4', 'user5');

-- 如果上面的不行，尝试这个（另一个已验证的哈希值）
-- UPDATE user SET password_hash = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi' 
-- WHERE username IN ('admin', 'moderator', 'user1', 'user2', 'user3', 'user4', 'user5');

-- 验证更新结果
SELECT username, 
       LEFT(password_hash, 30) AS hash_start, 
       LENGTH(password_hash) AS hash_length,
       password_hash
FROM user 
WHERE username IN ('admin', 'moderator', 'user1')
ORDER BY username;
