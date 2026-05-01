-- 帖子位置字段（供发帖/编辑填写交易地点）
ALTER TABLE `product`
  ADD COLUMN IF NOT EXISTS `item_location` varchar(120) DEFAULT NULL COMMENT '闲置物品位置/交易地点' AFTER `original_price`;

