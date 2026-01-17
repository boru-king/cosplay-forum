-- ============================================
-- 快速修复管理员角色关联
-- 执行此SQL后，admin用户将拥有ADMIN角色
-- ============================================

USE cosplay_forum;

-- 方法1：根据用户名自动查找并关联（推荐，最安全）
-- 删除admin用户的所有现有角色关联
DELETE FROM user_role 
WHERE user_id = (SELECT id FROM (SELECT id FROM user WHERE username = 'admin') AS u);

-- 重新关联admin用户和ADMIN角色
INSERT INTO user_role (user_id, role_id, created_at)
SELECT u.id, r.id, NOW(3)
FROM user u
CROSS JOIN role r
WHERE u.username = 'admin' 
  AND r.code = 'ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM user_role ur 
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

-- 验证结果
SELECT 
    u.username,
    r.code AS role_code,
    r.name AS role_name
FROM user u
JOIN user_role ur ON u.id = ur.user_id
JOIN role r ON ur.role_id = r.id
WHERE u.username = 'admin';

-- 如果上面的查询返回空结果，说明关联失败，请检查：
-- 1. user表中是否有username='admin'的用户
-- 2. role表中是否有code='ADMIN'的角色
-- 3. 执行以下查询检查：
--    SELECT id, username FROM user WHERE username = 'admin';
--    SELECT id, code FROM role WHERE code = 'ADMIN';
