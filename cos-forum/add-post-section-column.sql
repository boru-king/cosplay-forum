-- 为 post 表添加 section 字段
-- 用于存储作品的展区信息：技巧/妆造/展会/其他

USE cosplay_forum;

-- 检查字段是否存在，如果不存在则添加
ALTER TABLE post 
ADD COLUMN IF NOT EXISTS section VARCHAR(10) COMMENT '展区：技巧/妆造/展会/其他' 
AFTER style_tags;

-- 为 section 字段添加索引（可选，用于按展区查询）
ALTER TABLE post 
ADD INDEX IF NOT EXISTS idx_section (section);
