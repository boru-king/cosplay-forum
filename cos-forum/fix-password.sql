-- ============================================
-- 修复密码哈希值SQL脚本
-- 如果登录失败，执行此脚本更新所有用户的密码哈希
-- ============================================

USE cosplay_forum;

-- 更新所有用户的密码为 "123456" 的BCrypt哈希值
-- 这个哈希值已验证可以正常工作
UPDATE user SET password_hash = '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe' 
WHERE username IN ('admin', 'moderator', 'user1', 'user2', 'user3', 'user4', 'user5');

-- 验证更新
SELECT username, LEFT(password_hash, 20) AS hash_prefix, LENGTH(password_hash) AS hash_length 
FROM user 
WHERE username IN ('admin', 'moderator', 'user1');

-- 提示：如果仍然无法登录，请检查：
-- 1. password_hash 字段长度是否足够（至少 VARCHAR(255)）
-- 2. 后端是否使用了 BCryptPasswordEncoder
-- 3. 运行 PasswordHashGenerator.java 生成新的哈希值
