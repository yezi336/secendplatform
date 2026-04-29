-- 未读提醒：私信接收方已读标记、商品留言帖主已读标记
-- 执行前请确认表已存在

ALTER TABLE `private_message`
  ADD COLUMN `receiver_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '接收方是否已读(0未读1已读)' AFTER `content`;

UPDATE `private_message` SET `receiver_read` = 1;

ALTER TABLE `product_message`
  ADD COLUMN `owner_read` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '帖主是否已读访客留言(0未读1已读)' AFTER `content`;

UPDATE `product_message` SET `owner_read` = 1;
