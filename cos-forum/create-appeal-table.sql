-- 创建用户申诉表
-- 如果表已存在，可以先删除: DROP TABLE IF EXISTS appeal;

CREATE TABLE IF NOT EXISTS appeal (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL COMMENT '申诉用户ID',
    punish_id BIGINT UNSIGNED COMMENT '关联的处罚记录ID（可为null）',
    target_type VARCHAR(32) NOT NULL COMMENT '申诉目标类型：punish/post/comment',
    target_id BIGINT UNSIGNED NOT NULL COMMENT '申诉目标ID',
    type VARCHAR(32) NOT NULL COMMENT '申诉类型：punish/content/account',
    reason VARCHAR(255) COMMENT '申诉原因',
    content TEXT NOT NULL COMMENT '申诉内容详情',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '申诉状态：0待处理 1已通过 2已驳回',
    handle_reason VARCHAR(255) COMMENT '处理原因（管理员填写）',
    handler_id BIGINT UNSIGNED COMMENT '处理人ID（管理员）',
    handled_at DATETIME(3) COMMENT '处理时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    KEY idx_user_status(user_id, status),
    KEY idx_status_created(status, created_at),
    KEY idx_handler(handler_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户申诉表';
