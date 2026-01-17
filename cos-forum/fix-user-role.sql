-- ============================================
-- 修复用户角色关联SQL脚本
-- 确保admin用户有ADMIN角色
-- ============================================

USE cosplay_forum;

-- 方法1：根据用户名查找并关联角色（推荐）
-- 删除现有的admin用户角色关联
DELETE FROM user_role WHERE user_id = (SELECT id FROM user WHERE username = 'admin');

-- 重新关联admin用户和ADMIN角色
INSERT INTO user_role (user_id, role_id, created_at)
SELECT u.id, r.id, NOW(3)
FROM user u, role r
WHERE u.username = 'admin' AND r.code = 'ADMIN';

-- 同样修复moderator用户
DELETE FROM user_role WHERE user_id = (SELECT id FROM user WHERE username = 'moderator');
INSERT INTO user_role (user_id, role_id, created_at)
SELECT u.id, r.id, NOW(3)
FROM user u, role r
WHERE u.username = 'moderator' AND r.code = 'MODERATOR';

-- 验证关联结果
SELECT 
    u.id AS user_id,
    u.username,
    r.id AS role_id,
    r.code AS role_code,
    r.name AS role_name
FROM user u
JOIN user_role ur ON u.id = ur.user_id
JOIN role r ON ur.role_id = r.id
WHERE u.username IN ('admin', 'moderator', 'user1')
ORDER BY u.username, r.code;

-- 如果上面的方法不行，使用下面的方法（直接指定用户ID）
-- 注意：需要先查询实际的用户ID
-- SELECT id, username FROM user WHERE username = 'admin';
-- 假设admin的ID是3（根据你的日志显示），则执行：
-- DELETE FROM user_role WHERE user_id = 3;
-- INSERT INTO user_role (user_id, role_id, created_at)
-- VALUES (3, (SELECT id FROM role WHERE code = 'ADMIN'), NOW(3));
