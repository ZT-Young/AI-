-- ================================================================
-- AI智能客服电商平台数据库脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- ================================================================

CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- ================================================================
-- 1. 用户模块
-- ================================================================

-- 用户表
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT '' COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT '' COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    `gender` TINYINT DEFAULT 0 COMMENT '性别:0未知,1男,2女',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `member_level` INT DEFAULT 1 COMMENT '会员等级',
    `points` INT DEFAULT 0 COMMENT '积分',
    `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT '' COMMENT '最后登录IP',
    `wechat_openid` VARCHAR(100) DEFAULT '' COMMENT '微信OpenID',
    `wechat_unionid` VARCHAR(100) DEFAULT '' COMMENT '微信UnionID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0正常,1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_wechat_openid` (`wechat_openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户地址表
CREATE TABLE `user_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人手机号',
    `province` VARCHAR(50) NOT NULL COMMENT '省',
    `city` VARCHAR(50) NOT NULL COMMENT '市',
    `district` VARCHAR(50) NOT NULL COMMENT '区',
    `detail_address` VARCHAR(200) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址:0否,1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- ================================================================
-- 2. 商家模块
-- ================================================================

-- 商家表
CREATE TABLE `merchant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商家ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `shop_name` VARCHAR(100) NOT NULL COMMENT '店铺名称',
    `shop_logo` VARCHAR(500) DEFAULT '' COMMENT '店铺Logo',
    `shop_desc` TEXT COMMENT '店铺描述',
    `contact_name` VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `business_license` VARCHAR(500) DEFAULT '' COMMENT '营业执照URL',
    `id_card_front` VARCHAR(500) DEFAULT '' COMMENT '身份证正面URL',
    `id_card_back` VARCHAR(500) DEFAULT '' COMMENT '身份证反面URL',
    `category_id` BIGINT DEFAULT NULL COMMENT '主营类目ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待审核,1正常,2冻结,3驳回',
    `audit_remark` VARCHAR(500) DEFAULT '' COMMENT '审核备注',
    `commission_rate` DECIMAL(5,2) DEFAULT 5.00 COMMENT '佣金比例%',
    `settle_account` VARCHAR(100) DEFAULT '' COMMENT '结算账户',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家表';

-- 商家客服表
CREATE TABLE `merchant_staff` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `staff_name` VARCHAR(50) NOT NULL COMMENT '客服名称',
    `role` TINYINT DEFAULT 1 COMMENT '角色:1普通客服,2主管',
    `max_concurrent` INT DEFAULT 10 COMMENT '最大并发会话数',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0离线,1在线,2忙碌',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家客服表';

-- ================================================================
-- 3. 商品模块
-- ================================================================

-- 商品分类表
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(500) DEFAULT '' COMMENT '分类图标',
    `level` TINYINT DEFAULT 1 COMMENT '层级',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 品牌表
CREATE TABLE `brand` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
    `name` VARCHAR(100) NOT NULL COMMENT '品牌名称',
    `logo` VARCHAR(500) DEFAULT '' COMMENT '品牌Logo',
    `description` TEXT COMMENT '品牌描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- 商品SPU表
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `brand_id` BIGINT DEFAULT NULL COMMENT '品牌ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `subtitle` VARCHAR(500) DEFAULT '' COMMENT '副标题',
    `main_image` VARCHAR(500) NOT NULL COMMENT '主图URL',
    `images` JSON COMMENT '商品图片列表',
    `video` VARCHAR(500) DEFAULT '' COMMENT '视频URL',
    `detail` TEXT COMMENT '商品详情(HTML)',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `market_price` DECIMAL(10,2) DEFAULT NULL COMMENT '市场价',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `unit` VARCHAR(20) DEFAULT 'piece' COMMENT '单位',
    `weight` DECIMAL(10,2) DEFAULT NULL COMMENT '重量(kg)',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0下架,1上架,2待审核',
    `is_new` TINYINT DEFAULT 0 COMMENT '是否新品',
    `is_hot` TINYINT DEFAULT 0 COMMENT '是否热销',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    FULLTEXT KEY `ft_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SPU表';

-- 商品SKU表
CREATE TABLE `product_sku` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_code` VARCHAR(100) NOT NULL COMMENT 'SKU编码',
    `specs` JSON COMMENT '规格属性',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `image` VARCHAR(500) DEFAULT '' COMMENT 'SKU图片',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- ================================================================
-- 4. 订单模块
-- ================================================================

-- 订单表
CREATE TABLE `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `freight_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    `coupon_id` BIGINT DEFAULT NULL COMMENT '优惠券ID',
    `coupon_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠券抵扣金额',
    `points_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '积分抵扣金额',
    `points_used` INT DEFAULT 0 COMMENT '使用积分',
    `pay_type` TINYINT DEFAULT 1 COMMENT '支付方式:1微信,2支付宝,3余额',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `pay_trade_no` VARCHAR(100) DEFAULT '' COMMENT '支付交易号',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待支付,1待发货,2待收货,3已完成,4已取消,5已退款',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货电话',
    `receiver_address` VARCHAR(500) NOT NULL COMMENT '收货地址',
    `buyer_note` VARCHAR(500) DEFAULT '' COMMENT '买家备注',
    `seller_note` VARCHAR(500) DEFAULT '' COMMENT '卖家备注',
    `delivery_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `auto_receive_time` DATETIME DEFAULT NULL COMMENT '自动收货时间',
    `cancel_reason` VARCHAR(200) DEFAULT '' COMMENT '取消原因',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品表
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `sku_specs` VARCHAR(500) DEFAULT '' COMMENT 'SKU规格',
    `product_image` VARCHAR(500) DEFAULT '' COMMENT '商品图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `quantity` INT NOT NULL COMMENT '数量',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0正常,1退款中,2已退款',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- 物流信息表
CREATE TABLE `logistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `company` VARCHAR(50) DEFAULT '' COMMENT '物流公司',
    `tracking_no` VARCHAR(100) DEFAULT '' COMMENT '物流单号',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待发货,1已发货,2已签收',
    `traces` JSON COMMENT '物流轨迹',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_tracking_no` (`tracking_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流信息表';

-- ================================================================
-- 5. 支付模块
-- ================================================================

-- 支付记录表
CREATE TABLE `payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `payment_no` VARCHAR(50) NOT NULL COMMENT '支付单号',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `pay_type` TINYINT NOT NULL COMMENT '支付方式:1微信,2支付宝,3余额',
    `trade_no` VARCHAR(100) DEFAULT '' COMMENT '第三方交易号',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待支付,1支付成功,2支付失败,3已退款',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `refund_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ================================================================
-- 6. 售后模块
-- ================================================================

-- 售后申请表
CREATE TABLE `aftersale` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `aftersale_no` VARCHAR(50) NOT NULL COMMENT '售后单号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `type` TINYINT NOT NULL COMMENT '类型:1仅退款,2退货退款,3换货',
    `reason` VARCHAR(200) NOT NULL COMMENT '原因',
    `description` TEXT COMMENT '描述',
    `images` JSON COMMENT '凭证图片',
    `refund_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待处理,1商家同意,2商家拒绝,3用户退货中,4商家确认收货,5退款完成,6已取消',
    `reject_reason` VARCHAR(200) DEFAULT '' COMMENT '拒绝原因',
    `return_tracking_no` VARCHAR(100) DEFAULT '' COMMENT '退货物流单号',
    `return_company` VARCHAR(50) DEFAULT '' COMMENT '退货物流公司',
    `process_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_aftersale_no` (`aftersale_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后申请表';

-- ================================================================
-- 7. 营销模块
-- ================================================================

-- 优惠券模板表
CREATE TABLE `coupon_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID(NULL为平台券)',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` TINYINT NOT NULL COMMENT '类型:1满减,2折扣,3无门槛',
    `value` DECIMAL(10,2) NOT NULL COMMENT '面值/折扣率',
    `min_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低使用金额',
    `max_discount` DECIMAL(10,2) DEFAULT NULL COMMENT '最大优惠金额(折扣券用)',
    `total` INT NOT NULL COMMENT '发放总量',
    `used` INT DEFAULT 0 COMMENT '已使用数量',
    `per_limit` INT DEFAULT 1 COMMENT '每人限领数量',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `category_ids` JSON COMMENT '可用分类ID',
    `product_ids` JSON COMMENT '可用商品ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- 用户优惠券表
CREATE TABLE `user_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_template_id` BIGINT NOT NULL COMMENT '优惠券模板ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '使用订单ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0未使用,1已使用,2已过期',
    `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_template_id` (`coupon_template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 秒杀活动表
CREATE TABLE `seckill_activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `seckill_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `seckill_stock` INT NOT NULL COMMENT '秒杀库存',
    `seckill_limit` INT DEFAULT 1 COMMENT '每人限购',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0未开始,1进行中,2已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- ================================================================
-- 8. 购物车模块
-- ================================================================

-- 购物车表
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `checked` TINYINT DEFAULT 1 COMMENT '是否选中:0否,1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ================================================================
-- 9. 智能客服模块
-- ================================================================

-- 客服会话表
CREATE TABLE `cs_session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `session_no` VARCHAR(50) NOT NULL COMMENT '会话编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
    `staff_id` BIGINT DEFAULT NULL COMMENT '客服ID',
    `type` TINYINT DEFAULT 1 COMMENT '类型:1机器人,2人工',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0进行中,1已结束',
    `source` VARCHAR(50) DEFAULT '' COMMENT '来源页面',
    `order_no` VARCHAR(50) DEFAULT '' COMMENT '关联订单号',
    `satisfaction` TINYINT DEFAULT NULL COMMENT '满意度:1-5',
    `summary` TEXT COMMENT '会话摘要',
    `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_no` (`session_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_staff_id` (`staff_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服会话表';

-- 客服消息表
CREATE TABLE `cs_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender_type` TINYINT NOT NULL COMMENT '发送者类型:1用户,2机器人,3客服',
    `sender_id` BIGINT DEFAULT NULL COMMENT '发送者ID',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `content_type` TINYINT DEFAULT 1 COMMENT '内容类型:1文本,2图片,3商品卡片,4订单卡片,5系统消息',
    `extra_data` JSON COMMENT '扩展数据',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服消息表';

-- 客服知识库表
CREATE TABLE `cs_knowledge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID(NULL为平台通用)',
    `category` VARCHAR(50) NOT NULL COMMENT '分类',
    `question` VARCHAR(500) NOT NULL COMMENT '问题',
    `answer` TEXT NOT NULL COMMENT '回答',
    `keywords` VARCHAR(500) DEFAULT '' COMMENT '关键词',
    `hit_count` INT DEFAULT 0 COMMENT '命中次数',
    `useful_count` INT DEFAULT 0 COMMENT '有用次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服知识库表';

-- 客服快捷回复表
CREATE TABLE `cs_quick_reply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID(NULL为平台通用)',
    `staff_id` BIGINT DEFAULT NULL COMMENT '客服ID(NULL为公共)',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `category` VARCHAR(50) DEFAULT '' COMMENT '分类',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_staff_id` (`staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服快捷回复表';

-- ================================================================
-- 10. 工单模块
-- ================================================================

-- 工单表
CREATE TABLE `work_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '工单编号',
    `session_id` BIGINT DEFAULT NULL COMMENT '关联会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
    `type` TINYINT NOT NULL COMMENT '类型:1咨询,2投诉,3建议,4售后',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `images` JSON COMMENT '图片',
    `priority` TINYINT DEFAULT 2 COMMENT '优先级:1低,2中,3高,4紧急',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0待处理,1处理中,2待确认,3已关闭',
    `assignee_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `process_note` TEXT COMMENT '处理备注',
    `deadline` DATETIME DEFAULT NULL COMMENT '截止时间',
    `close_reason` VARCHAR(200) DEFAULT '' COMMENT '关闭原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_status` (`status`),
    KEY `idx_assignee_id` (`assignee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单表';

-- 工单流转记录表
CREATE TABLE `work_order_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `work_order_id` BIGINT NOT NULL COMMENT '工单ID',
    `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
    `operator_type` TINYINT NOT NULL COMMENT '操作人类型:1用户,2客服,3系统',
    `action` VARCHAR(50) NOT NULL COMMENT '操作',
    `content` TEXT COMMENT '内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_work_order_id` (`work_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单流转记录表';

-- ================================================================
-- 11. 评价模块
-- ================================================================

-- 商品评价表
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_item_id` BIGINT NOT NULL COMMENT '订单商品ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `rating` TINYINT NOT NULL COMMENT '评分:1-5',
    `content` TEXT COMMENT '评价内容',
    `images` JSON COMMENT '评价图片',
    `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名',
    `reply` TEXT COMMENT '商家回复',
    `reply_time` DATETIME DEFAULT NULL COMMENT '回复时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0隐藏,1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- ================================================================
-- 12. 消息通知模块
-- ================================================================

-- 系统消息表
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '类型:1系统,2订单,3活动,4客服',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `extra_data` JSON COMMENT '扩展数据',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息表';

-- ================================================================
-- 初始数据
-- ================================================================

-- 管理员用户(密码: admin123)
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `phone`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin', '13800000000', 1);

-- 商品分类
INSERT INTO `category` (`id`, `parent_id`, `name`, `level`, `sort`) VALUES
(1, 0, '服装鞋包', 1, 1),
(2, 0, '数码电器', 1, 2),
(3, 0, '美妆个护', 1, 3),
(4, 0, '食品生鲜', 1, 4),
(5, 0, '家居家装', 1, 5),
(6, 1, '男装', 2, 1),
(7, 1, '女装', 2, 2),
(8, 1, '鞋靴', 2, 3),
(9, 2, '手机', 2, 1),
(10, 2, '电脑', 2, 2);

-- 客服知识库初始数据
INSERT INTO `cs_knowledge` (`merchant_id`, `category`, `question`, `answer`, `keywords`) VALUES
(NULL, '物流', '我的快递到哪里了？', '您好，您可以在订单详情页查看物流信息。如有疑问，请提供订单号，我帮您查询。', '快递,物流,到哪了,查询'),
(NULL, '退换货', '如何申请退款？', '您好，申请退款步骤：进入"我的订单"→找到对应订单→点击"申请售后"→选择退款原因→提交申请。我们会在1-3个工作日内处理。', '退款,退货,退钱'),
(NULL, '支付', '支持哪些支付方式？', '您好，目前支持微信支付、支付宝支付、余额支付三种方式。', '支付,付款,微信,支付宝'),
(NULL, '发票', '如何开发票？', '您好，您可以在订单完成后申请电子发票。进入订单详情页，点击"申请发票"即可。', '发票,开票,电子发票'),
(NULL, '会员', '如何成为会员？', '您好，注册账号即成为普通会员。消费满一定金额可升级为更高等级会员，享受更多优惠。', '会员,等级,VIP');
