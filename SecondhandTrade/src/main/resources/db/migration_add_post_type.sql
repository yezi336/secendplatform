-- 已有数据库升级：为 product 表增加帖子类型，支持出售/求购
-- 执行前请备份数据

ALTER TABLE `product` ADD COLUMN `type` tinyint NOT NULL DEFAULT 1 COMMENT '1出售 2求购' AFTER `user_id`;
ALTER TABLE `product` MODIFY COLUMN `price` decimal(10,2) DEFAULT NULL COMMENT '出售价/期望价';
ALTER TABLE `product` ADD INDEX `idx_type` (`type`);
