-- ============================================
-- Cosplay论坛测试数据SQL脚本
-- ============================================

USE cosplay_forum;

-- ============================================
-- 1. 角色数据
-- ============================================
INSERT INTO role (code, name, description, created_at, updated_at) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限', NOW(3), NOW(3)),
('MODERATOR', '版主', '内容版主，负责内容审核', NOW(3), NOW(3)),
('USER', '普通用户', '普通注册用户', NOW(3), NOW(3));

-- ============================================
-- 2. 权限数据
-- ============================================
INSERT INTO permission (code, name, description, created_at, updated_at) VALUES
('admin:all', '管理员全部权限', '管理员所有操作权限', NOW(3), NOW(3)),
('post:create', '发布作品', '创建新作品', NOW(3), NOW(3)),
('post:edit', '编辑作品', '编辑自己的作品', NOW(3), NOW(3)),
('post:delete', '删除作品', '删除自己的作品', NOW(3), NOW(3)),
('post:audit', '审核作品', '审核用户提交的作品', NOW(3), NOW(3)),
('user:ban', '封禁用户', '封禁违规用户', NOW(3), NOW(3)),
('comment:create', '发表评论', '发表评论', NOW(3), NOW(3)),
('comment:delete', '删除评论', '删除评论', NOW(3), NOW(3));

-- ============================================
-- 3. 角色权限关联
-- ============================================
-- 管理员拥有所有权限
INSERT INTO role_permission (role_id, permission_id, created_at)
SELECT 1, id, NOW(3) FROM permission;

-- 版主拥有审核权限
INSERT INTO role_permission (role_id, permission_id, created_at) VALUES
(2, (SELECT id FROM permission WHERE code = 'post:audit'), NOW(3)),
(2, (SELECT id FROM permission WHERE code = 'post:create'), NOW(3)),
(2, (SELECT id FROM permission WHERE code = 'post:edit'), NOW(3)),
(2, (SELECT id FROM permission WHERE code = 'comment:create'), NOW(3));

-- 普通用户拥有基本权限
INSERT INTO role_permission (role_id, permission_id, created_at) VALUES
(3, (SELECT id FROM permission WHERE code = 'post:create'), NOW(3)),
(3, (SELECT id FROM permission WHERE code = 'post:edit'), NOW(3)),
(3, (SELECT id FROM permission WHERE code = 'comment:create'), NOW(3)),
(3, (SELECT id FROM permission WHERE code = 'comment:delete'), NOW(3));

-- ============================================
-- 4. 用户数据（密码都是: 123456）
-- ============================================
-- 注意：密码需要使用BCrypt加密
-- 以下哈希值都是 "123456" 的BCrypt哈希值（BCrypt每次生成都不同，但都能验证）
-- 如果登录失败，请运行 PasswordHashGenerator.java 生成新的哈希值
INSERT INTO user (username, email, phone, password_hash, nickname, avatar, intro, gender, birthday, tags, status, created_at, updated_at, deleted) VALUES
-- 管理员
('admin', 'admin@cosforum.com', '13800000001', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', '管理员', 'https://via.placeholder.com/100', '系统管理员', 1, '1990-01-01', '["管理员","二次元"]', 0, NOW(3), NOW(3), 0),
-- 版主
('moderator', 'moderator@cosforum.com', '13800000002', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', '版主小助手', 'https://via.placeholder.com/100', '内容审核版主', 2, '1992-05-15', '["版主","审核"]', 0, NOW(3), NOW(3), 0),
-- 普通用户
('user1', 'user1@cosforum.com', '13800000011', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', 'Cosplay爱好者1', 'https://via.placeholder.com/100', '热爱Cosplay的二次元爱好者', 1, '1995-03-20', '["Cosplay","二次元","摄影"]', 0, NOW(3), NOW(3), 0),
('user2', 'user2@cosforum.com', '13800000012', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', 'Cosplay爱好者2', 'https://via.placeholder.com/100', '专业Cosplay摄影师', 2, '1993-07-10', '["Cosplay","摄影","后期"]', 0, NOW(3), NOW(3), 0),
('user3', 'user3@cosforum.com', '13800000013', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', 'Cosplay爱好者3', 'https://via.placeholder.com/100', '喜欢角色扮演', 1, '1998-11-25', '["Cosplay","角色扮演"]', 0, NOW(3), NOW(3), 0),
('user4', 'user4@cosforum.com', '13800000014', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', 'Cosplay爱好者4', 'https://via.placeholder.com/100', '二次元文化传播者', 2, '1996-09-05', '["二次元","Cosplay","动漫"]', 0, NOW(3), NOW(3), 0),
('user5', 'user5@cosforum.com', '13800000015', '$2a$10$e0NRj2T4YeM.hV7ZpsDfI.rZHzf9H/7uGkFe7x8Alf0bq6RDLr5Oe', 'Cosplay爱好者5', 'https://via.placeholder.com/100', '妆造师', 1, '1994-12-30', '["妆造","Cosplay","美妆"]', 0, NOW(3), NOW(3), 0);

-- ============================================
-- 5. 用户角色关联（使用子查询确保正确关联）
-- ============================================
-- 删除可能存在的旧关联
DELETE FROM user_role;

-- 重新插入用户角色关联（使用子查询，不依赖用户ID）
INSERT INTO user_role (user_id, role_id, created_at)
SELECT u.id, r.id, NOW(3)
FROM user u, role r
WHERE (u.username = 'admin' AND r.code = 'ADMIN')
   OR (u.username = 'moderator' AND r.code = 'MODERATOR')
   OR (u.username IN ('user1', 'user2', 'user3', 'user4', 'user5') AND r.code = 'USER');

-- ============================================
-- 6. 标签数据
-- ============================================
-- 角色标签
INSERT INTO tag (name, type, hot_score, created_at, updated_at) VALUES
('初音未来', 'role', 150, NOW(3), NOW(3)),
('雷姆', 'role', 120, NOW(3), NOW(3)),
('蕾姆', 'role', 100, NOW(3), NOW(3)),
('五条悟', 'role', 180, NOW(3), NOW(3)),
('炭治郎', 'role', 90, NOW(3), NOW(3)),
('祢豆子', 'role', 110, NOW(3), NOW(3)),
('胡桃', 'role', 200, NOW(3), NOW(3)),
('刻晴', 'role', 160, NOW(3), NOW(3)),
('甘雨', 'role', 140, NOW(3), NOW(3)),
('八重神子', 'role', 130, NOW(3), NOW(3));

-- 番剧标签
INSERT INTO tag (name, type, hot_score, created_at, updated_at) VALUES
('原神', 'series', 300, NOW(3), NOW(3)),
('鬼灭之刃', 'series', 250, NOW(3), NOW(3)),
('咒术回战', 'series', 220, NOW(3), NOW(3)),
('Re:从零开始的异世界生活', 'series', 180, NOW(3), NOW(3)),
('Vocaloid', 'series', 150, NOW(3), NOW(3)),
('崩坏3', 'series', 120, NOW(3), NOW(3)),
('明日方舟', 'series', 100, NOW(3), NOW(3)),
('Fate系列', 'series', 90, NOW(3), NOW(3)),
('进击的巨人', 'series', 80, NOW(3), NOW(3)),
('我的英雄学院', 'series', 70, NOW(3), NOW(3));

-- 风格标签
INSERT INTO tag (name, type, hot_score, created_at, updated_at) VALUES
('甜美', 'style', 200, NOW(3), NOW(3)),
('酷炫', 'style', 180, NOW(3), NOW(3)),
('可爱', 'style', 160, NOW(3), NOW(3)),
('帅气', 'style', 140, NOW(3), NOW(3)),
('唯美', 'style', 120, NOW(3), NOW(3)),
('暗黑', 'style', 100, NOW(3), NOW(3)),
('古风', 'style', 90, NOW(3), NOW(3)),
('现代', 'style', 80, NOW(3), NOW(3)),
('日系', 'style', 70, NOW(3), NOW(3)),
('韩系', 'style', 60, NOW(3), NOW(3));

-- ============================================
-- 7. 作品数据
-- ============================================
INSERT INTO post (author_id, title, cover, content, images, role_tags, series_tags, style_tags, watermark_flag, status, audit_status, audit_reason, view_count, like_count, fav_count, comment_count, hot_score, created_at, updated_at, deleted) VALUES
-- 已通过审核的作品
(3, '初音未来 - 甜美风格Cosplay', 'https://via.placeholder.com/400x300', '这是一组初音未来的Cosplay作品，采用了甜美的风格，希望大家喜欢！', 
 '["https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600"]', 
 '["初音未来"]', '["Vocaloid"]', '["甜美","可爱"]', 1, 0, 1, NULL, 1250, 89, 45, 23, 2150, NOW(3), NOW(3), 0),
 
(4, '原神胡桃Cosplay - 暗黑风格', 'https://via.placeholder.com/400x300', '原神胡桃的暗黑风格Cosplay，还原度很高！', 
 '["https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600"]', 
 '["胡桃"]', '["原神"]', '["暗黑","帅气"]', 1, 0, 1, NULL, 2100, 156, 78, 45, 3450, NOW(3), NOW(3), 0),
 
(5, '咒术回战五条悟Cosplay', 'https://via.placeholder.com/400x300', '五条悟老师的Cosplay，眼神很到位！', 
 '["https://via.placeholder.com/800x600"]', 
 '["五条悟"]', '["咒术回战"]', '["帅气","酷炫"]', 0, 0, 1, NULL, 980, 67, 34, 18, 1450, NOW(3), NOW(3), 0),
 
(6, '鬼灭之刃炭治郎和祢豆子', 'https://via.placeholder.com/400x300', '兄妹组合Cosplay，很有爱！', 
 '["https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600"]', 
 '["炭治郎","祢豆子"]', '["鬼灭之刃"]', '["可爱","唯美"]', 1, 0, 1, NULL, 1560, 112, 56, 32, 2280, NOW(3), NOW(3), 0),
 
(7, '原神刻晴 - 古风Cosplay', 'https://via.placeholder.com/400x300', '刻晴的古风Cosplay，仙气十足！', 
 '["https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600"]', 
 '["刻晴"]', '["原神"]', '["古风","唯美"]', 1, 0, 1, NULL, 1890, 134, 67, 41, 2890, NOW(3), NOW(3), 0),

-- 待审核的作品
(3, 'Re:0 雷姆Cosplay - 新作品', 'https://via.placeholder.com/400x300', '雷姆的Cosplay作品，刚拍完，求审核！', 
 '["https://via.placeholder.com/800x600"]', 
 '["雷姆"]', '["Re:从零开始的异世界生活"]', '["可爱","甜美"]', 0, 0, 0, NULL, 0, 0, 0, 0, 0, NOW(3), NOW(3), 0),
 
(4, '原神甘雨Cosplay', 'https://via.placeholder.com/400x300', '甘雨的Cosplay，还在完善中', 
 '["https://via.placeholder.com/800x600", "https://via.placeholder.com/800x600"]', 
 '["甘雨"]', '["原神"]', '["唯美","可爱"]', 1, 0, 0, NULL, 0, 0, 0, 0, 0, NOW(3), NOW(3), 0),

-- 已驳回的作品
(5, '测试作品 - 已驳回', 'https://via.placeholder.com/400x300', '这是一个测试作品', 
 '["https://via.placeholder.com/800x600"]', 
 '["测试"]', '["测试"]', '["测试"]', 0, 0, 2, '内容不符合规范', 0, 0, 0, 0, 0, DATE_SUB(NOW(3), INTERVAL 2 DAY), DATE_SUB(NOW(3), INTERVAL 2 DAY), 0);

-- ============================================
-- 8. 作品标签关联
-- ============================================
INSERT INTO post_tag (post_id, tag_id, created_at) VALUES
-- 作品1的标签
(1, (SELECT id FROM tag WHERE name = '初音未来' AND type = 'role'), NOW(3)),
(1, (SELECT id FROM tag WHERE name = 'Vocaloid' AND type = 'series'), NOW(3)),
(1, (SELECT id FROM tag WHERE name = '甜美' AND type = 'style'), NOW(3)),
(1, (SELECT id FROM tag WHERE name = '可爱' AND type = 'style'), NOW(3)),
-- 作品2的标签
(2, (SELECT id FROM tag WHERE name = '胡桃' AND type = 'role'), NOW(3)),
(2, (SELECT id FROM tag WHERE name = '原神' AND type = 'series'), NOW(3)),
(2, (SELECT id FROM tag WHERE name = '暗黑' AND type = 'style'), NOW(3)),
(2, (SELECT id FROM tag WHERE name = '帅气' AND type = 'style'), NOW(3)),
-- 作品3的标签
(3, (SELECT id FROM tag WHERE name = '五条悟' AND type = 'role'), NOW(3)),
(3, (SELECT id FROM tag WHERE name = '咒术回战' AND type = 'series'), NOW(3)),
(3, (SELECT id FROM tag WHERE name = '帅气' AND type = 'style'), NOW(3)),
(3, (SELECT id FROM tag WHERE name = '酷炫' AND type = 'style'), NOW(3)),
-- 作品4的标签
(4, (SELECT id FROM tag WHERE name = '炭治郎' AND type = 'role'), NOW(3)),
(4, (SELECT id FROM tag WHERE name = '祢豆子' AND type = 'role'), NOW(3)),
(4, (SELECT id FROM tag WHERE name = '鬼灭之刃' AND type = 'series'), NOW(3)),
(4, (SELECT id FROM tag WHERE name = '可爱' AND type = 'style'), NOW(3)),
(4, (SELECT id FROM tag WHERE name = '唯美' AND type = 'style'), NOW(3)),
-- 作品5的标签
(5, (SELECT id FROM tag WHERE name = '刻晴' AND type = 'role'), NOW(3)),
(5, (SELECT id FROM tag WHERE name = '原神' AND type = 'series'), NOW(3)),
(5, (SELECT id FROM tag WHERE name = '古风' AND type = 'style'), NOW(3)),
(5, (SELECT id FROM tag WHERE name = '唯美' AND type = 'style'), NOW(3));

-- ============================================
-- 9. 点赞数据
-- ============================================
INSERT INTO post_like (post_id, user_id, created_at) VALUES
-- 作品1的点赞
(1, 4, NOW(3)), (1, 5, NOW(3)), (1, 6, NOW(3)), (1, 7, NOW(3)),
-- 作品2的点赞
(2, 3, NOW(3)), (2, 5, NOW(3)), (2, 6, NOW(3)), (2, 7, NOW(3)),
-- 作品3的点赞
(3, 3, NOW(3)), (3, 4, NOW(3)), (3, 6, NOW(3)),
-- 作品4的点赞
(4, 3, NOW(3)), (4, 4, NOW(3)), (4, 5, NOW(3)), (4, 7, NOW(3)),
-- 作品5的点赞
(5, 3, NOW(3)), (5, 4, NOW(3)), (5, 6, NOW(3)), (5, 7, NOW(3));

-- ============================================
-- 10. 收藏夹数据
-- ============================================
INSERT INTO favorite_folder (user_id, name, description, is_default, created_at, updated_at) VALUES
(3, '默认收藏夹', '系统默认收藏夹', 1, NOW(3), NOW(3)),
(3, '原神系列', '原神相关的Cosplay作品', 0, NOW(3), NOW(3)),
(3, '鬼灭之刃', '鬼灭之刃相关的作品', 0, NOW(3), NOW(3)),
(4, '默认收藏夹', '系统默认收藏夹', 1, NOW(3), NOW(3)),
(4, '精美作品', '收藏的精美Cosplay作品', 0, NOW(3), NOW(3)),
(5, '默认收藏夹', '系统默认收藏夹', 1, NOW(3), NOW(3));

-- ============================================
-- 11. 收藏数据
-- ============================================
INSERT INTO favorite_item (folder_id, user_id, post_id, created_at) VALUES
-- user3的收藏
((SELECT id FROM favorite_folder WHERE user_id = 3 AND is_default = 1), 3, 2, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 3 AND is_default = 1), 3, 4, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 3 AND name = '原神系列'), 3, 2, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 3 AND name = '原神系列'), 3, 5, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 3 AND name = '鬼灭之刃'), 3, 4, NOW(3)),
-- user4的收藏
((SELECT id FROM favorite_folder WHERE user_id = 4 AND is_default = 1), 4, 1, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 4 AND is_default = 1), 4, 5, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 4 AND name = '精美作品'), 4, 2, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 4 AND name = '精美作品'), 4, 4, NOW(3)),
-- user5的收藏
((SELECT id FROM favorite_folder WHERE user_id = 5 AND is_default = 1), 5, 1, NOW(3)),
((SELECT id FROM favorite_folder WHERE user_id = 5 AND is_default = 1), 5, 3, NOW(3));

-- ============================================
-- 12. 评论数据
-- ============================================
INSERT INTO comment (post_id, user_id, parent_id, root_id, content, floor, at_users, status, like_count, created_at, updated_at) VALUES
-- 作品1的评论
(1, 4, 0, 0, '太美了！还原度很高！', 1, NULL, 0, 5, NOW(3), NOW(3)),
(1, 5, 0, 0, '初音未来永远的神！', 2, NULL, 0, 3, NOW(3), NOW(3)),
(1, 6, 0, 0, '妆造很棒，摄影也很专业', 3, NULL, 0, 2, NOW(3), NOW(3)),
-- 作品1的回复
(1, 3, 1, 1, '谢谢支持！', 0, NULL, 0, 1, NOW(3), NOW(3)),
(1, 7, 1, 1, '同感！', 0, NULL, 0, 0, NOW(3), NOW(3)),

-- 作品2的评论
(2, 3, 0, 0, '胡桃的暗黑风格太帅了！', 1, NULL, 0, 8, NOW(3), NOW(3)),
(2, 5, 0, 0, '眼神很到位，很有感觉', 2, NULL, 0, 4, NOW(3), NOW(3)),
(2, 6, 0, 0, '求妆造教程！', 3, NULL, 0, 2, NOW(3), NOW(3)),
-- 作品2的回复
(2, 4, 3, 3, '可以私信我哦', 0, NULL, 0, 1, NOW(3), NOW(3)),

-- 作品3的评论
(3, 4, 0, 0, '五条悟老师！', 1, NULL, 0, 6, NOW(3), NOW(3)),
(3, 6, 0, 0, '还原度很高', 2, NULL, 0, 3, NOW(3), NOW(3)),

-- 作品4的评论
(4, 3, 0, 0, '兄妹组合太有爱了！', 1, NULL, 0, 7, NOW(3), NOW(3)),
(4, 5, 0, 0, '祢豆子好可爱', 2, NULL, 0, 5, NOW(3), NOW(3)),
(4, 7, 0, 0, '炭治郎也很帅', 3, NULL, 0, 3, NOW(3), NOW(3)),

-- 作品5的评论
(5, 3, 0, 0, '刻晴的古风造型太美了！', 1, NULL, 0, 9, NOW(3), NOW(3)),
(5, 4, 0, 0, '仙气十足', 2, NULL, 0, 4, NOW(3), NOW(3)),
(5, 6, 0, 0, '求拍摄地点', 3, NULL, 0, 2, NOW(3), NOW(3));

-- ============================================
-- 13. 更新作品的评论数（根据实际评论数）
-- ============================================
UPDATE post SET comment_count = (
    SELECT COUNT(*) FROM comment 
    WHERE comment.post_id = post.id 
    AND comment.parent_id = 0 
    AND comment.status = 0
) WHERE id IN (1, 2, 3, 4, 5);

-- ============================================
-- 14. 更新作品的热度分数
-- ============================================
UPDATE post SET hot_score = (
    view_count * 1 + like_count * 5 + fav_count * 3 + comment_count * 2
) WHERE id IN (1, 2, 3, 4, 5);

-- ============================================
-- 完成提示
-- ============================================
SELECT '测试数据导入完成！' AS message;
SELECT '管理员账号: admin, 密码: 123456' AS admin_info;
SELECT '版主账号: moderator, 密码: 123456' AS moderator_info;
SELECT '普通用户: user1-user5, 密码: 123456' AS user_info;
