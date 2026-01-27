-- 为moderator用户分配MODERATOR角色
USE cosplay_forum;

-- 检查并分配MODERATOR角色给moderator用户
INSERT INTO user_role (user_id, role_id, created_at)
SELECT 
    u.id,
    r.id,
    NOW(3)
FROM user u
CROSS JOIN role r
WHERE u.username = 'moderator'
  AND r.code = 'MODERATOR'
  AND NOT EXISTS (
    SELECT 1 
    FROM user_role ur 
    WHERE ur.user_id = u.id 
      AND ur.role_id = r.id
  );
