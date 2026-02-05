
CREATE TABLE IF NOT EXISTS `sensitive_word` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `word` varchar(64) NOT NULL COMMENT '敏感词',
  `hit_count` bigint NOT NULL DEFAULT '0' COMMENT '命中次数',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`),
  KEY `idx_hit` (`hit_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词库';
