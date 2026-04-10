-- ============================================
-- 数据库：sky_take_out
-- 描述：外卖系统数据库表结构
-- 创建时间：2026-03-05
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS sky_take_out DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE sky_take_out;

-- ============================================
-- 1. 员工表 (employee)
-- ============================================
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                            `username` varchar(32) NOT NULL COMMENT '用户名',
                            `name` varchar(32) NOT NULL COMMENT '姓名',
                            `password` varchar(64) NOT NULL COMMENT '密码',
                            `phone` varchar(11) NOT NULL COMMENT '手机号',
                            `sex` varchar(2) NOT NULL COMMENT '性别',
                            `id_number` varchar(18) DEFAULT NULL COMMENT '身份证号',
                            `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
                            `create_time` datetime NOT NULL COMMENT '创建时间',
                            `update_time` datetime NOT NULL COMMENT '更新时间',
                            `create_user` bigint(20) NOT NULL COMMENT '创建人 ID',
                            `update_user` bigint(20) NOT NULL COMMENT '修改人 ID',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='员工表';

-- ============================================
-- 2. 分类表 (category)
-- ============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                            `type` int(11) NOT NULL COMMENT '类型 1:菜品分类 2:套餐分类',
                            `name` varchar(32) NOT NULL COMMENT '分类名称',
                            `sort` int(11) NOT NULL DEFAULT '0' COMMENT '排序顺序',
                            `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
                            `create_time` datetime NOT NULL COMMENT '创建时间',
                            `update_time` datetime NOT NULL COMMENT '更新时间',
                            `create_user` bigint(20) NOT NULL COMMENT '创建人 ID',
                            `update_user` bigint(20) NOT NULL COMMENT '修改人 ID',
                            PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜品及套餐分类表';

-- ============================================
-- 3. 菜品表 (dish)
-- ============================================
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                        `name` varchar(32) NOT NULL COMMENT '菜品名称',
                        `category_id` bigint(20) NOT NULL COMMENT '菜品分类 ID',
                        `price` decimal(10,2) DEFAULT NULL COMMENT '菜品价格',
                        `image` varchar(255) DEFAULT NULL COMMENT '图片路径',
                        `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
                        `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 0:停售 1:起售',
                        `create_time` datetime NOT NULL COMMENT '创建时间',
                        `update_time` datetime NOT NULL COMMENT '更新时间',
                        `create_user` bigint(20) NOT NULL COMMENT '创建人 ID',
                        `update_user` bigint(20) NOT NULL COMMENT '修改人 ID',
                        PRIMARY KEY (`id`),
                        KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜品表';

-- ============================================
-- 4. 菜品口味表 (dish_flavor)
-- ============================================
DROP TABLE IF EXISTS `dish_flavor`;
CREATE TABLE `dish_flavor` (
                               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                               `dish_id` bigint(20) NOT NULL COMMENT '菜品 ID',
                               `name` varchar(32) DEFAULT NULL COMMENT '口味名称',
                               `value` varchar(255) DEFAULT NULL COMMENT '口味数据',
                               PRIMARY KEY (`id`),
                               KEY `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜品口味表';

-- ============================================
-- 5. 套餐表 (setmeal)
-- ============================================
DROP TABLE IF EXISTS `setmeal`;
CREATE TABLE `setmeal` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                           `category_id` bigint(20) NOT NULL COMMENT '套餐分类 ID',
                           `name` varchar(32) NOT NULL COMMENT '套餐名称',
                           `price` decimal(10,2) NOT NULL COMMENT '套餐价格',
                           `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 0:停用 1:启用',
                           `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
                           `image` varchar(255) DEFAULT NULL COMMENT '图片路径',
                           `create_time` datetime NOT NULL COMMENT '创建时间',
                           `update_time` datetime NOT NULL COMMENT '更新时间',
                           `create_user` bigint(20) NOT NULL COMMENT '创建人 ID',
                           `update_user` bigint(20) NOT NULL COMMENT '修改人 ID',
                           PRIMARY KEY (`id`),
                           KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐表';

-- ============================================
-- 6. 套餐菜品关系表 (setmeal_dish)
-- ============================================
DROP TABLE IF EXISTS `setmeal_dish`;
CREATE TABLE `setmeal_dish` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                                `setmeal_id` bigint(20) NOT NULL COMMENT '套餐 ID',
                                `dish_id` bigint(20) NOT NULL COMMENT '菜品 ID',
                                `name` varchar(32) DEFAULT NULL COMMENT '菜品名称（冗余字段）',
                                `price` decimal(10,2) DEFAULT NULL COMMENT '菜品原价',
                                `copies` int(11) NOT NULL COMMENT '份数',
                                PRIMARY KEY (`id`),
                                KEY `idx_setmeal_id` (`setmeal_id`),
                                KEY `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐菜品关系表';

-- ============================================
-- 7. 用户表 (user)
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                        `openid` varchar(45) DEFAULT NULL COMMENT '微信用户唯一标识',
                        `name` varchar(32) DEFAULT NULL COMMENT '姓名',
                        `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
                        `sex` varchar(2) DEFAULT NULL COMMENT '性别 0:女 1:男',
                        `id_number` varchar(18) DEFAULT NULL COMMENT '身份证号',
                        `avatar` varchar(255) DEFAULT NULL COMMENT '头像路径',
                        `create_time` datetime DEFAULT NULL COMMENT '注册时间',
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ============================================
-- 8. 地址簿表 (address_book)
-- ============================================
DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                                `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
                                `consignee` varchar(32) NOT NULL COMMENT '收货人',
                                `phone` varchar(11) NOT NULL COMMENT '手机号',
                                `sex` varchar(2) DEFAULT NULL COMMENT '性别 0:女 1:男',
                                `province_code` varchar(12) DEFAULT NULL COMMENT '省级区划编号',
                                `province_name` varchar(32) DEFAULT NULL COMMENT '省级名称',
                                `city_code` varchar(12) DEFAULT NULL COMMENT '市级区划编号',
                                `city_name` varchar(32) DEFAULT NULL COMMENT '市级名称',
                                `district_code` varchar(12) DEFAULT NULL COMMENT '区级区划编号',
                                `district_name` varchar(32) DEFAULT NULL COMMENT '区级名称',
                                `detail` varchar(128) DEFAULT NULL COMMENT '详细地址',
                                `label` varchar(32) DEFAULT NULL COMMENT '标签',
                                `is_default` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否默认 0:否 1:是',
                                PRIMARY KEY (`id`),
                                KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='地址簿表';

-- ============================================
-- 9. 订单表 (orders)
-- ============================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                          `number` varchar(50) NOT NULL COMMENT '订单号',
                          `status` int(11) NOT NULL DEFAULT '1' COMMENT '订单状态 1:待付款 2:待接单 3:已接单 4:派送中 5:已完成 6:已取消 7:退款',
                          `user_id` bigint(20) NOT NULL COMMENT '下单用户 ID',
                          `address_book_id` bigint(20) NOT NULL COMMENT '地址 ID',
                          `order_time` datetime NOT NULL COMMENT '下单时间',
                          `checkout_time` datetime DEFAULT NULL COMMENT '结账时间',
                          `pay_method` int(11) NOT NULL DEFAULT '1' COMMENT '支付方式 1:微信 2:支付宝',
                          `pay_status` int(11) NOT NULL DEFAULT '0' COMMENT '支付状态 0:未支付 1:已支付 2:退款',
                          `amount` decimal(10,2) NOT NULL COMMENT '实收金额',
                          `remark` varchar(100) DEFAULT NULL COMMENT '备注',
                          `user_name` varchar(32) DEFAULT NULL COMMENT '用户名',
                          `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
                          `address` varchar(255) DEFAULT NULL COMMENT '地址',
                          `consignee` varchar(32) DEFAULT NULL COMMENT '收货人',
                          `cancel_reason` varchar(255) DEFAULT NULL COMMENT '订单取消原因',
                          `rejection_reason` varchar(255) DEFAULT NULL COMMENT '订单拒绝原因',
                          `cancel_time` datetime DEFAULT NULL COMMENT '订单取消时间',
                          `estimated_delivery_time` datetime DEFAULT NULL COMMENT '预计送达时间',
                          `delivery_status` int(11) NOT NULL DEFAULT '1' COMMENT '配送状态 1:立即送出 0:选择具体时间',
                          `delivery_time` datetime DEFAULT NULL COMMENT '送达时间',
                          `pack_amount` int(11) NOT NULL COMMENT '打包费',
                          `tableware_number` int(11) NOT NULL COMMENT '餐具数量',
                          `tableware_status` int(11) NOT NULL DEFAULT '1' COMMENT '餐具数量状态 1:按餐量提供 0:选择具体数量',
                          PRIMARY KEY (`id`),
                          KEY `idx_user_id` (`user_id`),
                          KEY `idx_order_time` (`order_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- ============================================
-- 10. 订单明细表 (order_detail)
-- ============================================
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                                `name` varchar(32) NOT NULL COMMENT '名称',
                                `order_id` bigint(20) NOT NULL COMMENT '订单 ID',
                                `dish_id` bigint(20) DEFAULT NULL COMMENT '菜品 ID',
                                `setmeal_id` bigint(20) DEFAULT NULL COMMENT '套餐 ID',
                                `dish_flavor` varchar(50) DEFAULT NULL COMMENT '口味',
                                `number` int(11) NOT NULL DEFAULT '1' COMMENT '数量',
                                `amount` decimal(10,2) NOT NULL COMMENT '金额',
                                `image` varchar(255) DEFAULT NULL COMMENT '图片路径',
                                PRIMARY KEY (`id`),
                                KEY `idx_order_id` (`order_id`),
                                KEY `idx_dish_id` (`dish_id`),
                                KEY `idx_setmeal_id` (`setmeal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单明细表';

-- ============================================
-- 11. 购物车表 (shopping_cart)
-- ============================================
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
                                 `name` varchar(32) DEFAULT NULL COMMENT '名称',
                                 `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
                                 `dish_id` bigint(20) DEFAULT NULL COMMENT '菜品 ID',
                                 `setmeal_id` bigint(20) DEFAULT NULL COMMENT '套餐 ID',
                                 `dish_flavor` varchar(50) DEFAULT NULL COMMENT '口味',
                                 `number` int(11) NOT NULL DEFAULT '1' COMMENT '数量',
                                 `amount` decimal(10,2) NOT NULL COMMENT '金额',
                                 `image` varchar(255) DEFAULT NULL COMMENT '图片路径',
                                 `create_time` datetime NOT NULL COMMENT '创建时间',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_user_id` (`user_id`),
                                 KEY `idx_dish_id` (`dish_id`),
                                 KEY `idx_setmeal_id` (`setmeal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='购物车表';

-- ============================================
-- 初始化数据 - 管理员账号
-- ============================================
INSERT INTO employee (username, name, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user)
VALUES ('admin', '管理员', 'e10adc3949ba59abbe56e057f20f883e', '13800138000', '1', '110101199001011234', 1, NOW(), NOW(), 1, 1);

-- ============================================
-- 说明：
-- 1. 所有表使用 InnoDB 存储引擎
-- 2. 字符集统一使用 utf8mb4
-- 3. 主键均为自增 ID
-- 4. 公共字段（create_time, update_time, create_user, update_user）遵循自动填充规范
-- 5. 金额字段使用 decimal(10,2) 确保精度
-- 6. 外键关系通过应用层维护，未设置物理外键约束
-- ============================================
