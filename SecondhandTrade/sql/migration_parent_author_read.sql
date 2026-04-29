-- 留言收件箱：被回复人未读标记（他人回复我的留言时通知我）
ALTER TABLE `product_message`
  ADD COLUMN `parent_author_read` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '被回复人是否已读该条回复(仅存在 parent_message_id 时有效) 0未读 1已读' AFTER `owner_read`;
