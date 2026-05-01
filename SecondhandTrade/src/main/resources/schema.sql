-- 重庆理工大学二手交易平台 - 数据库初始化脚本
-- 数据库名: cqut_secondhand (请先创建: CREATE DATABASE cqut_secondhand DEFAULT CHARACTER SET utf8mb4;)

-- 用户表（若已存在可跳过）
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `student_id` varchar(20) DEFAULT NULL COMMENT '学号',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `college` varchar(50) DEFAULT NULL COMMENT '学院',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `status` int DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `user_type` int DEFAULT '1' COMMENT '用户类型 1学生 2教师',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_student_id` (`student_id`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

INSERT INTO `category` (`name`, `sort_order`) VALUES
('数码电子', 1),
('教材书籍', 2),
('生活用品', 3),
('运动器材', 4),
('服饰鞋包', 5),
('其他', 99);

-- 帖子表（出售/求购统一，type: 1出售 2求购）
CREATE TABLE IF NOT EXISTS `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '发布者ID',
  `type` tinyint NOT NULL DEFAULT '1' COMMENT '1出售 2求购',
  `category_id` int NOT NULL COMMENT '分类ID',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `description` text COMMENT '描述',
  `price` decimal(10,2) DEFAULT NULL COMMENT '出售价/期望价(求购可空)',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价(出售用)',
  `item_location` varchar(120) DEFAULT NULL COMMENT '闲置物品位置/交易地点',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图',
  `images` varchar(1000) DEFAULT NULL COMMENT '多图，逗号分隔',
  `status` int DEFAULT '1' COMMENT '0下架/关闭 1在售/有效 2已售/已解决',
  `view_count` int DEFAULT '0' COMMENT '浏览次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表(出售/求购)';

-- 商品留言表
CREATE TABLE IF NOT EXISTS `product_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `user_id` bigint NOT NULL COMMENT '留言用户ID',
  `parent_message_id` bigint DEFAULT NULL COMMENT '父留言ID（用于帖主回复同一留言）',
  `content` varchar(500) NOT NULL COMMENT '留言内容',
  `owner_read` tinyint NOT NULL DEFAULT '1' COMMENT '帖主是否已读访客留言 0未读 1已读',
  `parent_author_read` tinyint NOT NULL DEFAULT '1' COMMENT '被回复人是否已读该条回复(仅存在 parent_message_id 时有效) 0未读 1已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_parent_message_id` (`parent_message_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品留言';

-- 私信消息表
CREATE TABLE IF NOT EXISTS `private_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `content` varchar(500) NOT NULL COMMENT '消息内容',
  `receiver_read` tinyint NOT NULL DEFAULT '0' COMMENT '接收方是否已读 0未读 1已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信消息';

-- 用户收藏表
CREATE TABLE IF NOT EXISTS `user_collection` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏';

-- 订单/交易表
CREATE TABLE IF NOT EXISTS `trade_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) DEFAULT NULL COMMENT '订单号',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `seller_id` bigint NOT NULL COMMENT '卖家ID',
  `buyer_id` bigint NOT NULL COMMENT '买家ID',
  `status` int DEFAULT '0' COMMENT '状态 0待确认 1已确认 2已完成 3已取消',
  `price` decimal(10,2) NOT NULL COMMENT '成交价',
  `remark` varchar(200) DEFAULT NULL COMMENT '买家备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_seller_id` (`seller_id`),
  KEY `idx_buyer_id` (`buyer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易订单';

-- 帖子举报表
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

-- 举报处理日志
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

-- 默认管理员账号（密码初始为 admin123，首次登录后建议立即修改）
INSERT INTO `user` (`username`, `password`, `student_id`, `real_name`, `email`, `phone`, `college`, `grade`, `avatar_url`, `status`, `user_type`)
SELECT 'admin', 'admin123', '90000000000', '系统管理员', 'admin@cqut.edu.cn', '19900000000', '信息中心', '系统', '/default-avatar.png', 1, 9
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'admin');
