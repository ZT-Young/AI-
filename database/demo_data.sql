SET NAMES utf8mb4;
USE ecommerce;

INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `email`, `gender`, `status`, `member_level`, `points`, `balance`) VALUES
(2, 'demo_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '演示用户', 'https://api.dicebear.com/7.x/avataaars/svg?seed=demo', '13900000001', 'demo@example.com', 1, 1, 2, 1680, 288.00),
(3, 'merchant_a', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '优选数码店主', 'https://api.dicebear.com/7.x/avataaars/svg?seed=merchant-a', '13900000002', 'merchant-a@example.com', 1, 1, 1, 0, 0.00),
(4, 'merchant_b', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '品质生活店主', 'https://api.dicebear.com/7.x/avataaars/svg?seed=merchant-b', '13900000003', 'merchant-b@example.com', 2, 1, 1, 0, 0.00)
ON DUPLICATE KEY UPDATE `nickname` = VALUES(`nickname`), `avatar` = VALUES(`avatar`), `email` = VALUES(`email`), `gender` = VALUES(`gender`), `status` = VALUES(`status`), `member_level` = VALUES(`member_level`), `points` = VALUES(`points`), `balance` = VALUES(`balance`);

INSERT INTO `user_address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`) VALUES
(1, 2, '张三', '13900000001', '广东省', '深圳市', '南山区', '科技园 AI 大厦 18 楼', 1),
(2, 2, '张三', '13900000001', '上海市', '上海市', '浦东新区', '世纪大道 100 号', 0)
ON DUPLICATE KEY UPDATE `receiver_name` = VALUES(`receiver_name`), `receiver_phone` = VALUES(`receiver_phone`), `province` = VALUES(`province`), `city` = VALUES(`city`), `district` = VALUES(`district`), `detail_address` = VALUES(`detail_address`), `is_default` = VALUES(`is_default`);

INSERT INTO `merchant` (`id`, `user_id`, `shop_name`, `shop_logo`, `shop_desc`, `contact_name`, `contact_phone`, `business_license`, `id_card_front`, `id_card_back`, `category_id`, `status`, `audit_remark`, `commission_rate`, `settle_account`) VALUES
(1, 3, 'AI优选数码旗舰店', 'https://picsum.photos/seed/shop-digital/200/200', '专注手机、电脑与智能硬件，官方正品，极速发货。', '李经理', '13900000002', 'https://picsum.photos/seed/license-a/600/400', 'https://picsum.photos/seed/id-a1/600/400', 'https://picsum.photos/seed/id-a2/600/400', 2, 1, '审核通过', 5.00, '622200000000000001'),
(2, 4, '品质生活严选馆', 'https://picsum.photos/seed/shop-life/200/200', '服饰鞋包、美妆个护、食品生鲜、家居好物一站购齐。', '王经理', '13900000003', 'https://picsum.photos/seed/license-b/600/400', 'https://picsum.photos/seed/id-b1/600/400', 'https://picsum.photos/seed/id-b2/600/400', 1, 1, '审核通过', 4.50, '622200000000000002')
ON DUPLICATE KEY UPDATE `shop_name` = VALUES(`shop_name`), `shop_logo` = VALUES(`shop_logo`), `shop_desc` = VALUES(`shop_desc`), `contact_name` = VALUES(`contact_name`), `contact_phone` = VALUES(`contact_phone`), `status` = VALUES(`status`), `audit_remark` = VALUES(`audit_remark`), `commission_rate` = VALUES(`commission_rate`), `settle_account` = VALUES(`settle_account`);

INSERT INTO `merchant_staff` (`id`, `merchant_id`, `user_id`, `staff_name`, `role`, `max_concurrent`, `status`) VALUES
(1, 1, 3, '数码客服小智', 2, 20, 1),
(2, 2, 4, '生活客服小美', 2, 20, 1)
ON DUPLICATE KEY UPDATE `staff_name` = VALUES(`staff_name`), `role` = VALUES(`role`), `max_concurrent` = VALUES(`max_concurrent`), `status` = VALUES(`status`);

INSERT INTO `brand` (`id`, `name`, `logo`, `description`, `sort`, `status`) VALUES
(1, 'Apple', 'https://picsum.photos/seed/apple-logo/200/200', '高端智能设备品牌', 100, 1),
(2, 'Huawei', 'https://picsum.photos/seed/huawei-logo/200/200', '智能终端与生态产品品牌', 95, 1),
(3, 'Xiaomi', 'https://picsum.photos/seed/xiaomi-logo/200/200', '高性价比智能硬件品牌', 90, 1),
(4, 'Lenovo', 'https://picsum.photos/seed/lenovo-logo/200/200', '电脑与办公设备品牌', 80, 1),
(5, 'UrbanStyle', 'https://picsum.photos/seed/fashion-logo/200/200', '都市潮流服饰品牌', 70, 1),
(6, 'BeautyPro', 'https://picsum.photos/seed/beauty-logo/200/200', '美妆个护品牌', 60, 1),
(7, 'FreshFarm', 'https://picsum.photos/seed/food-logo/200/200', '新鲜食品生鲜品牌', 50, 1),
(8, 'HomePlus', 'https://picsum.photos/seed/home-logo/200/200', '品质家居生活品牌', 40, 1)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `logo` = VALUES(`logo`), `description` = VALUES(`description`), `sort` = VALUES(`sort`), `status` = VALUES(`status`);

INSERT INTO `product` (`id`, `merchant_id`, `category_id`, `brand_id`, `name`, `subtitle`, `main_image`, `images`, `video`, `detail`, `price`, `market_price`, `sales`, `stock`, `unit`, `weight`, `status`, `is_new`, `is_hot`, `is_recommend`, `sort`) VALUES
(1, 1, 9, 1, 'iPhone 15 Pro 256GB', 'A17 Pro 芯片，钛金属机身，限时直降', 'https://picsum.photos/seed/iphone15pro/600/600', '["https://picsum.photos/seed/iphone15pro-a/800/800","https://picsum.photos/seed/iphone15pro-b/800/800"]', '', '<p>旗舰影像系统，强劲性能，官方正品。</p>', 7999.00, 8999.00, 358, 120, '台', 0.35, 1, 1, 1, 1, 100),
(2, 1, 9, 2, 'Huawei Mate 60 Pro', '卫星通信，超可靠昆仑玻璃', 'https://picsum.photos/seed/mate60pro/600/600', '["https://picsum.photos/seed/mate60pro-a/800/800","https://picsum.photos/seed/mate60pro-b/800/800"]', '', '<p>高端商务旗舰，续航强劲。</p>', 6499.00, 6999.00, 426, 90, '台', 0.38, 1, 0, 1, 1, 98),
(3, 1, 9, 3, 'Xiaomi 14 Ultra', '徕卡光学，全焦段四摄', 'https://picsum.photos/seed/xiaomi14ultra/600/600', '["https://picsum.photos/seed/xiaomi14ultra-a/800/800","https://picsum.photos/seed/xiaomi14ultra-b/800/800"]', '', '<p>影像旗舰，性能释放出色。</p>', 5999.00, 6499.00, 285, 150, '台', 0.36, 1, 1, 1, 1, 96),
(4, 1, 10, 1, 'MacBook Air 13 英寸 M3', '轻薄便携，全天候续航', 'https://picsum.photos/seed/macbookairm3/600/600', '["https://picsum.photos/seed/macbookairm3-a/800/800","https://picsum.photos/seed/macbookairm3-b/800/800"]', '', '<p>M3 芯片，适合学习办公与创作。</p>', 8999.00, 9499.00, 168, 60, '台', 1.24, 1, 1, 0, 1, 94),
(5, 1, 10, 4, 'Lenovo 小新 Pro 14', '高刷屏，标压处理器，办公学习首选', 'https://picsum.photos/seed/lenovo-pro14/600/600', '["https://picsum.photos/seed/lenovo-pro14-a/800/800","https://picsum.photos/seed/lenovo-pro14-b/800/800"]', '', '<p>轻薄高性能笔记本，性价比之选。</p>', 5299.00, 5999.00, 211, 80, '台', 1.45, 1, 0, 1, 1, 92),
(6, 2, 6, 5, '男士轻商务休闲夹克', '防风舒适，春秋百搭', 'https://picsum.photos/seed/men-jacket/600/600', '["https://picsum.photos/seed/men-jacket-a/800/800","https://picsum.photos/seed/men-jacket-b/800/800"]', '', '<p>立体剪裁，通勤休闲都好穿。</p>', 299.00, 499.00, 832, 500, '件', 0.80, 1, 1, 1, 1, 90),
(7, 2, 7, 5, '女士法式碎花连衣裙', '温柔显瘦，约会通勤皆宜', 'https://picsum.photos/seed/women-dress/600/600', '["https://picsum.photos/seed/women-dress-a/800/800","https://picsum.photos/seed/women-dress-b/800/800"]', '', '<p>亲肤面料，优雅版型。</p>', 239.00, 399.00, 756, 420, '件', 0.50, 1, 1, 1, 1, 88),
(8, 2, 8, 5, '轻跑缓震运动鞋', '舒适回弹，日常跑步通勤', 'https://picsum.photos/seed/running-shoes/600/600', '["https://picsum.photos/seed/running-shoes-a/800/800","https://picsum.photos/seed/running-shoes-b/800/800"]', '', '<p>缓震中底，透气鞋面。</p>', 359.00, 599.00, 694, 360, '双', 0.90, 1, 0, 1, 1, 86),
(9, 2, 3, 6, '玻尿酸补水精华套装', '深层补水，修护屏障', 'https://picsum.photos/seed/beauty-serum/600/600', '["https://picsum.photos/seed/beauty-serum-a/800/800","https://picsum.photos/seed/beauty-serum-b/800/800"]', '', '<p>清爽不黏腻，适合多种肤质。</p>', 189.00, 299.00, 519, 300, '套', 0.40, 1, 1, 0, 1, 84),
(10, 2, 4, 7, '智利车厘子 2kg 礼盒', '新鲜空运，果径饱满', 'https://picsum.photos/seed/cherry-box/600/600', '["https://picsum.photos/seed/cherry-box-a/800/800","https://picsum.photos/seed/cherry-box-b/800/800"]', '', '<p>冷链配送，鲜甜多汁。</p>', 168.00, 238.00, 1032, 260, '盒', 2.20, 1, 1, 1, 1, 82),
(11, 2, 5, 8, '北欧风床上四件套', '全棉亲肤，简约耐看', 'https://picsum.photos/seed/bedding-set/600/600', '["https://picsum.photos/seed/bedding-set-a/800/800","https://picsum.photos/seed/bedding-set-b/800/800"]', '', '<p>高支高密面料，舒适睡眠。</p>', 399.00, 699.00, 388, 180, '套', 2.50, 1, 0, 0, 1, 80),
(12, 1, 2, 3, '智能蓝牙降噪耳机 Pro', '主动降噪，超长续航', 'https://picsum.photos/seed/noise-earbuds/600/600', '["https://picsum.photos/seed/noise-earbuds-a/800/800","https://picsum.photos/seed/noise-earbuds-b/800/800"]', '', '<p>沉浸听音，低延迟游戏模式。</p>', 499.00, 799.00, 621, 220, '副', 0.20, 1, 1, 1, 1, 78)
ON DUPLICATE KEY UPDATE `merchant_id` = VALUES(`merchant_id`), `category_id` = VALUES(`category_id`), `brand_id` = VALUES(`brand_id`), `name` = VALUES(`name`), `subtitle` = VALUES(`subtitle`), `main_image` = VALUES(`main_image`), `images` = VALUES(`images`), `detail` = VALUES(`detail`), `price` = VALUES(`price`), `market_price` = VALUES(`market_price`), `sales` = VALUES(`sales`), `stock` = VALUES(`stock`), `unit` = VALUES(`unit`), `weight` = VALUES(`weight`), `status` = VALUES(`status`), `is_new` = VALUES(`is_new`), `is_hot` = VALUES(`is_hot`), `is_recommend` = VALUES(`is_recommend`), `sort` = VALUES(`sort`);

INSERT INTO `product_sku` (`id`, `product_id`, `sku_code`, `specs`, `price`, `stock`, `image`, `sales`, `status`) VALUES
(1, 1, 'IP15P-256-BLUE', '{"颜色":"蓝色钛金属","存储":"256GB"}', 7999.00, 60, 'https://picsum.photos/seed/iphone15pro-blue/600/600', 180, 1),
(2, 1, 'IP15P-256-BLACK', '{"颜色":"黑色钛金属","存储":"256GB"}', 7999.00, 60, 'https://picsum.photos/seed/iphone15pro-black/600/600', 178, 1),
(3, 2, 'MATE60P-512-BLACK', '{"颜色":"雅川青","存储":"512GB"}', 6499.00, 90, 'https://picsum.photos/seed/mate60pro-green/600/600', 426, 1),
(4, 3, 'MI14U-512-WHITE', '{"颜色":"白色","存储":"512GB"}', 5999.00, 150, 'https://picsum.photos/seed/xiaomi14ultra-white/600/600', 285, 1),
(5, 4, 'MBA-M3-8-256', '{"颜色":"午夜色","内存":"8GB","硬盘":"256GB"}', 8999.00, 60, 'https://picsum.photos/seed/macbookairm3-midnight/600/600', 168, 1),
(6, 5, 'LENOVO-PRO14-32-1T', '{"颜色":"深空灰","内存":"32GB","硬盘":"1TB"}', 5299.00, 80, 'https://picsum.photos/seed/lenovo-pro14-gray/600/600', 211, 1),
(7, 6, 'JACKET-BLACK-L', '{"颜色":"黑色","尺码":"L"}', 299.00, 180, 'https://picsum.photos/seed/men-jacket-black/600/600', 300, 1),
(8, 6, 'JACKET-KHAKI-XL', '{"颜色":"卡其","尺码":"XL"}', 299.00, 160, 'https://picsum.photos/seed/men-jacket-khaki/600/600', 280, 1),
(9, 7, 'DRESS-FLOWER-M', '{"颜色":"碎花","尺码":"M"}', 239.00, 220, 'https://picsum.photos/seed/women-dress-flower/600/600', 390, 1),
(10, 7, 'DRESS-FLOWER-L', '{"颜色":"碎花","尺码":"L"}', 239.00, 200, 'https://picsum.photos/seed/women-dress-flower-l/600/600', 366, 1),
(11, 8, 'SHOES-WHITE-42', '{"颜色":"白色","尺码":"42"}', 359.00, 180, 'https://picsum.photos/seed/running-shoes-white/600/600', 340, 1),
(12, 8, 'SHOES-BLACK-43', '{"颜色":"黑色","尺码":"43"}', 359.00, 180, 'https://picsum.photos/seed/running-shoes-black/600/600', 354, 1),
(13, 9, 'SERUM-SET-3PCS', '{"规格":"三件套"}', 189.00, 300, 'https://picsum.photos/seed/beauty-serum-set/600/600', 519, 1),
(14, 10, 'CHERRY-2KG-JJ', '{"规格":"2kg","等级":"JJ"}', 168.00, 260, 'https://picsum.photos/seed/cherry-box-jj/600/600', 1032, 1),
(15, 11, 'BEDDING-BLUE-200', '{"颜色":"雾蓝","尺寸":"200x230cm"}', 399.00, 180, 'https://picsum.photos/seed/bedding-blue/600/600', 388, 1),
(16, 12, 'EARBUDS-PRO-WHITE', '{"颜色":"云白"}', 499.00, 120, 'https://picsum.photos/seed/noise-earbuds-white/600/600', 350, 1),
(17, 12, 'EARBUDS-PRO-BLACK', '{"颜色":"曜石黑"}', 499.00, 100, 'https://picsum.photos/seed/noise-earbuds-black/600/600', 271, 1)
ON DUPLICATE KEY UPDATE `product_id` = VALUES(`product_id`), `sku_code` = VALUES(`sku_code`), `specs` = VALUES(`specs`), `price` = VALUES(`price`), `stock` = VALUES(`stock`), `image` = VALUES(`image`), `sales` = VALUES(`sales`), `status` = VALUES(`status`);

INSERT INTO `cart` (`id`, `user_id`, `product_id`, `sku_id`, `quantity`, `checked`) VALUES
(1, 2, 1, 1, 1, 1),
(2, 2, 10, 14, 2, 1),
(3, 2, 12, 16, 1, 0)
ON DUPLICATE KEY UPDATE `product_id` = VALUES(`product_id`), `sku_id` = VALUES(`sku_id`), `quantity` = VALUES(`quantity`), `checked` = VALUES(`checked`);

INSERT INTO `coupon_template` (`id`, `merchant_id`, `name`, `type`, `value`, `min_amount`, `max_discount`, `total`, `used`, `per_limit`, `start_time`, `end_time`, `category_ids`, `product_ids`, `status`) VALUES
(1, NULL, '平台满300减30', 1, 30.00, 300.00, NULL, 1000, 126, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', '[1,2,3,4,5]', NULL, 1),
(2, 1, '数码旗舰店满5000减300', 1, 300.00, 5000.00, NULL, 500, 88, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', '[2,9,10]', NULL, 1),
(3, 2, '生活馆 9 折券', 2, 0.90, 100.00, 100.00, 800, 210, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', '[1,3,4,5,6,7,8]', NULL, 1)
ON DUPLICATE KEY UPDATE `merchant_id` = VALUES(`merchant_id`), `name` = VALUES(`name`), `type` = VALUES(`type`), `value` = VALUES(`value`), `min_amount` = VALUES(`min_amount`), `max_discount` = VALUES(`max_discount`), `total` = VALUES(`total`), `used` = VALUES(`used`), `per_limit` = VALUES(`per_limit`), `start_time` = VALUES(`start_time`), `end_time` = VALUES(`end_time`), `category_ids` = VALUES(`category_ids`), `product_ids` = VALUES(`product_ids`), `status` = VALUES(`status`);

INSERT INTO `user_coupon` (`id`, `user_id`, `coupon_template_id`, `order_id`, `status`, `receive_time`, `use_time`) VALUES
(1, 2, 1, NULL, 0, '2026-05-01 10:00:00', NULL),
(2, 2, 2, 1, 1, '2026-05-01 10:05:00', '2026-05-10 14:20:00'),
(3, 2, 3, NULL, 0, '2026-05-02 11:00:00', NULL)
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`), `coupon_template_id` = VALUES(`coupon_template_id`), `order_id` = VALUES(`order_id`), `status` = VALUES(`status`), `receive_time` = VALUES(`receive_time`), `use_time` = VALUES(`use_time`);

INSERT INTO `order` (`id`, `order_no`, `user_id`, `merchant_id`, `total_amount`, `pay_amount`, `freight_amount`, `discount_amount`, `coupon_id`, `coupon_amount`, `points_amount`, `points_used`, `pay_type`, `pay_time`, `pay_trade_no`, `status`, `receiver_name`, `receiver_phone`, `receiver_address`, `buyer_note`, `seller_note`, `delivery_time`, `receive_time`, `auto_receive_time`, `cancel_reason`, `cancel_time`, `create_time`) VALUES
(1, 'ORD202605100001', 2, 1, 8498.00, 8198.00, 0.00, 300.00, 2, 300.00, 0.00, 0, 2, '2026-05-10 14:20:00', 'ALI202605100001', 3, '张三', '13900000001', '广东省深圳市南山区科技园 AI 大厦 18 楼', '请尽快发货', '', '2026-05-10 18:30:00', '2026-05-13 09:30:00', '2026-05-17 18:30:00', '', NULL, '2026-05-10 14:18:00'),
(2, 'ORD202605120002', 2, 2, 527.00, 497.00, 0.00, 30.00, 1, 30.00, 0.00, 0, 1, '2026-05-12 09:15:00', 'WX202605120002', 2, '张三', '13900000001', '广东省深圳市南山区科技园 AI 大厦 18 楼', '', '', '2026-05-12 16:45:00', NULL, '2026-05-19 16:45:00', '', NULL, '2026-05-12 09:12:00'),
(3, 'ORD202605140003', 2, 2, 168.00, 168.00, 0.00, 0.00, NULL, 0.00, 0.00, 0, 3, NULL, '', 0, '张三', '13900000001', '上海市上海市浦东新区世纪大道 100 号', '周末配送', '', NULL, NULL, NULL, '', NULL, '2026-05-14 20:30:00')
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`), `merchant_id` = VALUES(`merchant_id`), `total_amount` = VALUES(`total_amount`), `pay_amount` = VALUES(`pay_amount`), `freight_amount` = VALUES(`freight_amount`), `discount_amount` = VALUES(`discount_amount`), `coupon_id` = VALUES(`coupon_id`), `coupon_amount` = VALUES(`coupon_amount`), `points_amount` = VALUES(`points_amount`), `points_used` = VALUES(`points_used`), `pay_type` = VALUES(`pay_type`), `pay_time` = VALUES(`pay_time`), `pay_trade_no` = VALUES(`pay_trade_no`), `status` = VALUES(`status`), `receiver_name` = VALUES(`receiver_name`), `receiver_phone` = VALUES(`receiver_phone`), `receiver_address` = VALUES(`receiver_address`), `buyer_note` = VALUES(`buyer_note`), `seller_note` = VALUES(`seller_note`), `delivery_time` = VALUES(`delivery_time`), `receive_time` = VALUES(`receive_time`), `auto_receive_time` = VALUES(`auto_receive_time`), `cancel_reason` = VALUES(`cancel_reason`), `cancel_time` = VALUES(`cancel_time`), `create_time` = VALUES(`create_time`);

INSERT INTO `order_item` (`id`, `order_id`, `order_no`, `product_id`, `sku_id`, `product_name`, `sku_specs`, `product_image`, `price`, `quantity`, `total_amount`, `status`) VALUES
(1, 1, 'ORD202605100001', 1, 1, 'iPhone 15 Pro 256GB', '{"颜色":"蓝色钛金属","存储":"256GB"}', 'https://picsum.photos/seed/iphone15pro/600/600', 7999.00, 1, 7999.00, 0),
(2, 1, 'ORD202605100001', 12, 16, '智能蓝牙降噪耳机 Pro', '{"颜色":"云白"}', 'https://picsum.photos/seed/noise-earbuds/600/600', 499.00, 1, 499.00, 0),
(3, 2, 'ORD202605120002', 6, 7, '男士轻商务休闲夹克', '{"颜色":"黑色","尺码":"L"}', 'https://picsum.photos/seed/men-jacket/600/600', 299.00, 1, 299.00, 0),
(4, 2, 'ORD202605120002', 9, 13, '玻尿酸补水精华套装', '{"规格":"三件套"}', 'https://picsum.photos/seed/beauty-serum/600/600', 189.00, 1, 189.00, 0),
(5, 3, 'ORD202605140003', 10, 14, '智利车厘子 2kg 礼盒', '{"规格":"2kg","等级":"JJ"}', 'https://picsum.photos/seed/cherry-box/600/600', 168.00, 1, 168.00, 0)
ON DUPLICATE KEY UPDATE `order_id` = VALUES(`order_id`), `order_no` = VALUES(`order_no`), `product_id` = VALUES(`product_id`), `sku_id` = VALUES(`sku_id`), `product_name` = VALUES(`product_name`), `sku_specs` = VALUES(`sku_specs`), `product_image` = VALUES(`product_image`), `price` = VALUES(`price`), `quantity` = VALUES(`quantity`), `total_amount` = VALUES(`total_amount`), `status` = VALUES(`status`);

INSERT INTO `logistics` (`id`, `order_id`, `order_no`, `company`, `tracking_no`, `status`, `traces`) VALUES
(1, 1, 'ORD202605100001', '顺丰速运', 'SF202605100001', 2, '[{"time":"2026-05-10 18:30:00","content":"商家已发货"},{"time":"2026-05-11 09:20:00","content":"快件到达深圳转运中心"},{"time":"2026-05-13 09:30:00","content":"已签收"}]'),
(2, 2, 'ORD202605120002', '京东物流', 'JD202605120002', 1, '[{"time":"2026-05-12 16:45:00","content":"商家已发货"},{"time":"2026-05-13 08:15:00","content":"运输中"}]')
ON DUPLICATE KEY UPDATE `order_id` = VALUES(`order_id`), `order_no` = VALUES(`order_no`), `company` = VALUES(`company`), `tracking_no` = VALUES(`tracking_no`), `status` = VALUES(`status`), `traces` = VALUES(`traces`);

INSERT INTO `payment` (`id`, `payment_no`, `order_no`, `user_id`, `amount`, `pay_type`, `trade_no`, `status`, `pay_time`, `refund_amount`, `refund_time`) VALUES
(1, 'PAY202605100001', 'ORD202605100001', 2, 8198.00, 2, 'ALI202605100001', 1, '2026-05-10 14:20:00', 0.00, NULL),
(2, 'PAY202605120002', 'ORD202605120002', 2, 497.00, 1, 'WX202605120002', 1, '2026-05-12 09:15:00', 0.00, NULL)
ON DUPLICATE KEY UPDATE `order_no` = VALUES(`order_no`), `user_id` = VALUES(`user_id`), `amount` = VALUES(`amount`), `pay_type` = VALUES(`pay_type`), `trade_no` = VALUES(`trade_no`), `status` = VALUES(`status`), `pay_time` = VALUES(`pay_time`), `refund_amount` = VALUES(`refund_amount`), `refund_time` = VALUES(`refund_time`);

INSERT INTO `review` (`id`, `order_id`, `order_item_id`, `product_id`, `sku_id`, `user_id`, `merchant_id`, `rating`, `content`, `images`, `is_anonymous`, `reply`, `reply_time`, `status`) VALUES
(1, 1, 1, 1, 1, 2, 1, 5, '手机质感很好，发货也快。', '[]', 0, '感谢您的支持，欢迎再次光临。', '2026-05-14 10:00:00', 1),
(2, 1, 2, 12, 16, 2, 1, 5, '降噪效果不错，续航满意。', '[]', 0, '', NULL, 1)
ON DUPLICATE KEY UPDATE `order_id` = VALUES(`order_id`), `order_item_id` = VALUES(`order_item_id`), `product_id` = VALUES(`product_id`), `sku_id` = VALUES(`sku_id`), `user_id` = VALUES(`user_id`), `merchant_id` = VALUES(`merchant_id`), `rating` = VALUES(`rating`), `content` = VALUES(`content`), `images` = VALUES(`images`), `is_anonymous` = VALUES(`is_anonymous`), `reply` = VALUES(`reply`), `reply_time` = VALUES(`reply_time`), `status` = VALUES(`status`);

INSERT INTO `cs_quick_reply` (`id`, `merchant_id`, `staff_id`, `title`, `content`, `category`, `sort`) VALUES
(1, NULL, NULL, '欢迎语', '您好，欢迎咨询 AI 智能客服，请问有什么可以帮您？', '通用', 100),
(2, 1, 1, '数码售后', '您好，数码商品支持 7 天无理由退货，质量问题可享受官方保修。', '售后', 90),
(3, 2, 2, '物流说明', '您好，生活馆商品一般 48 小时内发货，生鲜商品默认冷链配送。', '物流', 80)
ON DUPLICATE KEY UPDATE `merchant_id` = VALUES(`merchant_id`), `staff_id` = VALUES(`staff_id`), `title` = VALUES(`title`), `content` = VALUES(`content`), `category` = VALUES(`category`), `sort` = VALUES(`sort`);

INSERT INTO `cs_session` (`id`, `session_no`, `user_id`, `merchant_id`, `staff_id`, `type`, `status`, `source`, `order_no`, `satisfaction`, `summary`, `start_time`, `end_time`) VALUES
(1, 'CS202605130001', 2, 1, 1, 2, 1, '订单详情', 'ORD202605100001', 5, '用户咨询物流进度，客服已告知签收状态。', '2026-05-13 09:00:00', '2026-05-13 09:08:00')
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`), `merchant_id` = VALUES(`merchant_id`), `staff_id` = VALUES(`staff_id`), `type` = VALUES(`type`), `status` = VALUES(`status`), `source` = VALUES(`source`), `order_no` = VALUES(`order_no`), `satisfaction` = VALUES(`satisfaction`), `summary` = VALUES(`summary`), `start_time` = VALUES(`start_time`), `end_time` = VALUES(`end_time`);

INSERT INTO `cs_message` (`id`, `session_id`, `sender_type`, `sender_id`, `content`, `content_type`, `extra_data`, `is_read`, `create_time`) VALUES
(1, 1, 1, 2, '我的订单什么时候到？', 1, NULL, 1, '2026-05-13 09:01:00'),
(2, 1, 3, 1, '您好，您的订单已于今天 09:30 签收，如有问题可以继续联系我。', 1, NULL, 1, '2026-05-13 09:02:00')
ON DUPLICATE KEY UPDATE `session_id` = VALUES(`session_id`), `sender_type` = VALUES(`sender_type`), `sender_id` = VALUES(`sender_id`), `content` = VALUES(`content`), `content_type` = VALUES(`content_type`), `extra_data` = VALUES(`extra_data`), `is_read` = VALUES(`is_read`), `create_time` = VALUES(`create_time`);

INSERT INTO `work_order` (`id`, `order_no`, `session_id`, `user_id`, `merchant_id`, `type`, `title`, `description`, `images`, `priority`, `status`, `assignee_id`, `process_note`, `deadline`, `close_reason`) VALUES
(1, 'WO202605130001', 1, 2, 1, 1, '咨询订单物流', '用户咨询订单 ORD202605100001 的物流签收情况。', '[]', 2, 3, 1, '已回复用户，工单关闭。', '2026-05-15 18:00:00', '已解决')
ON DUPLICATE KEY UPDATE `session_id` = VALUES(`session_id`), `user_id` = VALUES(`user_id`), `merchant_id` = VALUES(`merchant_id`), `type` = VALUES(`type`), `title` = VALUES(`title`), `description` = VALUES(`description`), `images` = VALUES(`images`), `priority` = VALUES(`priority`), `status` = VALUES(`status`), `assignee_id` = VALUES(`assignee_id`), `process_note` = VALUES(`process_note`), `deadline` = VALUES(`deadline`), `close_reason` = VALUES(`close_reason`);

INSERT INTO `work_order_log` (`id`, `work_order_id`, `operator_id`, `operator_type`, `action`, `content`) VALUES
(1, 1, 2, 1, 'create', '用户创建物流咨询工单'),
(2, 1, 1, 2, 'close', '客服处理完成并关闭工单')
ON DUPLICATE KEY UPDATE `work_order_id` = VALUES(`work_order_id`), `operator_id` = VALUES(`operator_id`), `operator_type` = VALUES(`operator_type`), `action` = VALUES(`action`), `content` = VALUES(`content`);

INSERT INTO `notification` (`id`, `user_id`, `type`, `title`, `content`, `extra_data`, `is_read`) VALUES
(1, 2, 1, '欢迎使用 AI 智能客服电商平台', '您的账号已准备好，快去挑选喜欢的商品吧。', NULL, 0),
(2, 2, 2, '订单已发货', '订单 ORD202605120002 已由京东物流发出。', '{"orderNo":"ORD202605120002"}', 0),
(3, 2, 3, '优惠券到账', '平台满300减30优惠券已到账。', '{"couponId":1}', 1)
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`), `type` = VALUES(`type`), `title` = VALUES(`title`), `content` = VALUES(`content`), `extra_data` = VALUES(`extra_data`), `is_read` = VALUES(`is_read`);


UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 1;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 2;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 3;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 4;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 5;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1520975954732-35dd22299614?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 6;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1485968579580-b6d095142e6e?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 7;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 8;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 9;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1528821128474-27f963b062bf?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1528821128474-27f963b062bf?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1559181567-c3190ca9959b?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 10;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 11;

UPDATE `product` SET
  `main_image` = 'https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?auto=format&fit=crop&w=900&q=85',
  `images` = '["https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?auto=format&fit=crop&w=1000&q=85","https://images.unsplash.com/photo-1572569511254-d8f925fe2cbb?auto=format&fit=crop&w=1000&q=85"]'
WHERE `id` = 12;

UPDATE `product_sku` s JOIN `product` p ON s.product_id = p.id SET s.image = p.main_image;

UPDATE `order_item` oi JOIN `product` p ON oi.product_id = p.id SET oi.product_image = p.main_image;
