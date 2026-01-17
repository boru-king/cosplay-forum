-- ============================================
-- 检查用户角色关联SQL脚本
-- 用于诊断权限问题
-- ============================================

USE cosplay_forum;

-- 1. 检查用户信息
SELECT id, username, email, status FROM user WHERE username = 'admin';

-- 2. 检查角色信息
SELECT id, code, name FROM role WHERE code = 'ADMIN';

-- 3. 检查用户角色关联
SELECT 
    u.id AS user_id,
    u.username,
    ur.role_id,
    r.code AS role_code,
    r.name AS role_name
FROM user u
LEFT JOIN user_role ur ON u.id = ur.user_id
LEFT JOIN role r ON ur.role_id = r.id
WHERE u.username = 'admin';

-- 4. 检查所有用户的角色
SELECT 
    u.username,
    GROUP_CONCAT(r.code) AS roles
FROM user u
LEFT JOIN user_role ur ON u.id = ur.user_id
LEFT JOIN role r ON ur.role_id = r.id
GROUP BY u.id, u.username
ORDER BY u.username;

-- 5. 如果admin没有ADMIN角色，执行修复
-- 注意：根据实际查询结果调整用户ID
SELECT 
    '修复SQL（请根据上面的查询结果调整用户ID）:' AS instruction,
    CONCAT('DELETE FROM user_role WHERE user_id = ', u.id, ';') AS delete_sql,
    CONCAT('INSERT INTO user_role (user_id, role_id, created_at) VALUES (', u.id, ', (SELECT id FROM role WHERE code = ''ADMIN''), NOW(3));') AS insert_sql
FROM user u
WHERE u.username = 'admin'
AND NOT EXISTS (
    SELECT 1 FROM user_role ur 
    JOIN role r ON ur.role_id = r.id 
    WHERE ur.user_id = u.id AND r.code = 'ADMIN'
);
