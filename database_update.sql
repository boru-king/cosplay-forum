-- 1. 去除敏感词等级字段
ALTER TABLE sensitive_word DROP COLUMN level;

-- 2. 去除版主角色及相关关联
-- 删除用户与版主角色的关联
DELETE FROM user_role WHERE role_id IN (SELECT id FROM role WHERE code = 'MODERATOR');
-- 删除版主角色的权限关联
DELETE FROM role_permission WHERE role_id IN (SELECT id FROM role WHERE code = 'MODERATOR');
-- 删除版主角色
DELETE FROM role WHERE code = 'MODERATOR';

-- 3. 创建举报表
CREATE TABLE IF NOT EXISTS `report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reporter_id` bigint NOT NULL COMMENT '举报人ID',
  `target_type` varchar(20) NOT NULL COMMENT '目标类型(POST/COMMENT)',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `reason` varchar(255) NOT NULL COMMENT '举报原因',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态(0:待处理 1:已恢复 2:确认违规)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_reporter_id` (`reporter_id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='举报表';

-- 4. Add homepage_config to user table
ALTER TABLE `user` ADD COLUMN `homepage_config` TEXT DEFAULT NULL COMMENT '个人主页配置';

-- 5. 创建用户关注表
CREATE TABLE IF NOT EXISTS `user_follow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `follower_id` bigint NOT NULL COMMENT '关注者ID',
  `followed_id` bigint NOT NULL COMMENT '被关注者ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_followed` (`follower_id`, `followed_id`),
  KEY `idx_follower_id` (`follower_id`),
  KEY `idx_followed_id` (`followed_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户关注表';
