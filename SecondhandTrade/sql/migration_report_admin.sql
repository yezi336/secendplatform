-- 帖子举报功能 + 管理员账号增量脚本

CREATE TABLE IF NOT EXISTS `product_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL COMMENT '被举报帖子ID',
  `reporter_id` bigint NOT NULL COMMENT '举报人ID',
  `reason` varchar(100) NOT NULL COMMENT '举报理由',
  `detail` varchar(500) DEFAULT NULL COMMENT '补充说明',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审核 1违规 2不违规',
  `review_admin_id` bigint DEFAULT NULL COMMENT '审核管理员ID',
  `review_note` varchar(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_reporter_id` (`reporter_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子举报记录';

CREATE TABLE IF NOT EXISTS `product_report_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `report_id` bigint NOT NULL COMMENT '举报ID',
  `product_id` bigint NOT NULL COMMENT '帖子ID',
  `admin_id` bigint DEFAULT NULL COMMENT '管理员ID',
  `old_status` tinyint DEFAULT NULL COMMENT '处理前状态',
  `new_status` tinyint DEFAULT NULL COMMENT '处理后状态',
  `action` varchar(32) DEFAULT 'none' COMMENT '处理动作',
  `note` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_report_id` (`report_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报处理日志';

INSERT INTO `user` (`username`, `password`, `student_id`, `real_name`, `email`, `phone`, `college`, `grade`, `avatar_url`, `status`, `user_type`)
SELECT 'admin', 'admin123', '90000000000', '系统管理员', 'admin@cqut.edu.cn', '19900000000', '信息中心', '系统', '/default-avatar.png', 1, 9
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'admin');

