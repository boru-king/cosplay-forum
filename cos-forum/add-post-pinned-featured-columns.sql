-- 为 post 表添加 is_pinned 和 is_featured 字段
-- 用于版主对作品进行置顶和精华标记
USE cosplay_forum;

ALTER TABLE post
ADD COLUMN IF NOT EXISTS is_pinned TINYINT(1) DEFAULT 0 COMMENT '是否置顶：0否 1是'
AFTER watermark_flag;

ALTER TABLE post
ADD COLUMN IF NOT EXISTS is_featured TINYINT(1) DEFAULT 0 COMMENT '是否精华：0否 1是'
AFTER is_pinned;

ALTER TABLE post
ADD INDEX IF NOT EXISTS idx_pinned (is_pinned);

ALTER TABLE post
ADD INDEX IF NOT EXISTS idx_featured (is_featured);
