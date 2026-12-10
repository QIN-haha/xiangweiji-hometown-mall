-- 乡味集·家乡特色产品交易平台
-- MySQL 8.0 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS hometown_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hometown_mall;
DROP TABLE IF EXISTS audit_record;
DROP TABLE IF EXISTS banner;
DROP TABLE IF EXISTS logistics;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS address;
DROP TABLE IF EXISTS payment_record;
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_item;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS shop;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    nickname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'BUYER',
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME,
    CONSTRAINT uk_user_username UNIQUE (username)
);

CREATE TABLE shop (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    logo VARCHAR(255),
    description VARCHAR(1000),
    province VARCHAR(50),
    city VARCHAR(50),
    address VARCHAR(255),
    contact_name VARCHAR(50),
    contact_phone VARCHAR(20),
    license_no VARCHAR(100),
    status INT NOT NULL DEFAULT 0,
    reject_reason VARCHAR(255),
    rating DECIMAL(3,1) DEFAULT 5.0,
    sales_count INT DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME
);
CREATE INDEX idx_shop_user ON shop(user_id);
CREATE INDEX idx_shop_status ON shop(status);

CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    icon VARCHAR(50),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    subtitle VARCHAR(255),
    main_image VARCHAR(255),
    detail_images TEXT,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT NOT NULL DEFAULT 0,
    sales INT DEFAULT 0,
    unit VARCHAR(20) DEFAULT '份',
    origin VARCHAR(100),
    spec VARCHAR(100),
    description TEXT,
    status INT NOT NULL DEFAULT 0,
    reject_reason VARCHAR(255),
    is_hot INT DEFAULT 0,
    is_new INT DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME
);
CREATE INDEX idx_product_shop ON product(shop_id);
CREATE INDEX idx_product_category ON product(category_id);
CREATE INDEX idx_product_status ON product(status);

CREATE TABLE cart_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    checked INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
);
CREATE INDEX idx_cart_user ON cart_item(user_id);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(40) NOT NULL,
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    freight DECIMAL(10,2) DEFAULT 0,
    status INT NOT NULL DEFAULT 0,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(255),
    remark VARCHAR(255),
    pay_time DATETIME,
    ship_time DATETIME,
    finish_time DATETIME,
    cancel_time DATETIME,
    create_time DATETIME,
    update_time DATETIME,
    CONSTRAINT uk_order_no UNIQUE (order_no)
);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_shop ON orders(shop_id);
CREATE INDEX idx_orders_status ON orders(status);

CREATE TABLE order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(100),
    product_image VARCHAR(255),
    price DECIMAL(10,2),
    quantity INT,
    subtotal DECIMAL(10,2),
    reviewed INT DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME
);
CREATE INDEX idx_order_item_order ON order_item(order_id);

CREATE TABLE payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(40),
    pay_no VARCHAR(60),
    amount DECIMAL(10,2),
    pay_type VARCHAR(20),
    status INT DEFAULT 1,
    pay_time DATETIME,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(50),
    phone VARCHAR(20),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail VARCHAR(255),
    is_default INT DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    user_name VARCHAR(50),
    avatar VARCHAR(255),
    rating INT DEFAULT 5,
    content VARCHAR(1000),
    images TEXT,
    reply VARCHAR(500),
    create_time DATETIME,
    update_time DATETIME
);
CREATE INDEX idx_review_product ON review(product_id);

CREATE TABLE favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE logistics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    company VARCHAR(50),
    tracking_no VARCHAR(60),
    status VARCHAR(30),
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE audit_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(20),
    target_id BIGINT,
    target_name VARCHAR(100),
    auditor_id BIGINT,
    auditor_name VARCHAR(50),
    result INT,
    remark VARCHAR(255),
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE banner (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100),
    subtitle VARCHAR(255),
    image VARCHAR(255),
    link VARCHAR(255),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
);

INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(1, 'admin', '123456', '平台管理员', '乡味集小管家', '13800000001', 'admin@xiangweiji.cn', '/images/avatar/admin.svg', 'ADMIN', 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(2, 'merchant', '123456', '陈守田', '麦香坊老陈', '13800000002', 'chen@xiangweiji.cn', '/images/avatar/m1.svg', 'MERCHANT', 1, '2026-11-02 09:10:00', '2026-11-02 09:10:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(3, 'buyer', '123456', '林小满', '小满', '13800000003', 'lin@example.com', '/images/avatar/u1.svg', 'BUYER', 1, '2026-11-03 10:20:00', '2026-11-03 10:20:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(4, 'merchant2', '123456', '周巧云', '太行巧云', '13800000004', 'zhou@xiangweiji.cn', '/images/avatar/m2.svg', 'MERCHANT', 1, '2026-11-04 11:00:00', '2026-11-04 11:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(5, 'buyer2', '123456', '赵一禾', '一禾', '13800000005', 'zhao@example.com', '/images/avatar/u2.svg', 'BUYER', 1, '2026-11-05 12:00:00', '2026-11-05 12:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(6, 'merchant3', '123456', '李麦香', '汴梁麦香', '13800000006', 'li@xiangweiji.cn', '/images/avatar/m3.svg', 'BUYER', 1, '2026-11-20 14:00:00', '2026-11-20 14:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(7, 'buyer3', '123456', '周远', '远行客', '13800000007', 'zhouyuan@example.com', '/images/avatar/u3.svg', 'BUYER', 1, '2026-11-21 15:00:00', '2026-11-21 15:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(8, 'merchant4', '123456', '张茶生', '茶山张伯', '13800000008', 'zhang@xiangweiji.cn', '/images/avatar/m4.svg', 'MERCHANT', 1, '2026-11-06 09:00:00', '2026-11-06 09:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(9, 'merchant5', '123456', '王守义', '烧鸡老铺', '13800000009', 'wang@xiangweiji.cn', '/images/avatar/m5.svg', 'MERCHANT', 1, '2026-11-07 09:00:00', '2026-11-07 09:00:00');
INSERT INTO sys_user (id, username, password, real_name, nickname, phone, email, avatar, role, status, create_time, update_time) VALUES
(10, 'merchant6', '123456', '孙怀山', '怀山药农', '13800000010', 'sun@xiangweiji.cn', '/images/avatar/m6.svg', 'MERCHANT', 1, '2026-11-08 09:00:00', '2026-11-08 09:00:00');

INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(1, 2, '豫北麦香坊', '/images/products/rice.jpg', '扎根黄河故道，只做当季新粮。从田间到餐桌，保留中原麦香与米香。', '河南省', '新乡市', '原阳县太平镇粮食产业园 6 号', '陈守田', '13800000002', '91410725MA3X0001', 1, 4.9, 3260, '2026-11-02 10:00:00', '2026-11-02 10:00:00');
INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(2, 4, '太行山珍馆', '/images/products/mushroom.jpg', '太行山深处的合作社直供，蜂蜜、菌菇、核桃油，山货有山味。', '河南省', '焦作市', '修武县云台山镇岸上村 18 号', '周巧云', '13800000004', '91410821MA3X0002', 1, 4.8, 1890, '2026-11-04 11:30:00', '2026-11-04 11:30:00');
INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(3, 6, '汴梁宋韵', '/images/products/embroidered-fan.jpg', '开封非遗手作集合店，汴绣、宋瓷与菊花茶，把宋式审美带回家。', '河南省', '开封市', '龙亭区宋都御街 32 号', '李麦香', '13800000006', '91410202MA3X0003', 0, 5.0, 0, '2026-12-05 14:30:00', '2026-12-05 14:30:00');
INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(4, 8, '信阳毛尖茶庄', '/images/products/green-tea.jpg', '来自浉河港核心产区，明前手工采制，一杯喝到豫南春天。', '河南省', '信阳市', '浉河区浉河港镇茶山 9 号', '张茶生', '13800000008', '91411502MA3X0004', 1, 4.9, 2780, '2026-11-06 09:30:00', '2026-11-06 09:30:00');
INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(5, 9, '道口烧鸡老铺', '/images/products/roast-chicken.jpg', '滑县老字号，八味香料老汤慢卤，真空锁鲜发往全国。', '河南省', '安阳市', '滑县道口镇卫河路 88 号', '王守义', '13800000009', '91410526MA3X0005', 1, 4.7, 4120, '2026-11-07 10:00:00', '2026-11-07 10:00:00');
INSERT INTO shop (id, user_id, name, logo, description, province, city, address, contact_name, contact_phone, license_no, status, rating, sales_count, create_time, update_time) VALUES
(6, 10, '怀川山药人家', '/images/products/yam.jpg', '温县垆土地铁棍山药，合作社现挖现发，粉糯拉丝。', '河南省', '焦作市', '温县番田镇山药种植基地', '孙怀山', '13800000010', '91410825MA3X0006', 1, 4.8, 1560, '2026-11-08 10:00:00', '2026-11-08 10:00:00');

INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (1, 0, '粮油米面', 'Grain', 1, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (2, 0, '茶叶饮品', 'Coffee', 2, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (3, 0, '传统糕点', 'IceCream', 3, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (4, 0, '肉禽熟食', 'Dish', 4, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (5, 0, '山珍干货', 'Sunny', 5, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (6, 0, '时令果蔬', 'Apple', 6, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (7, 0, '调味酱料', 'Bowl', 7, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (8, 0, '手工艺品', 'Brush', 8, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (9, 0, '非遗文创', 'MagicStick', 9, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (10, 0, '养生滋补', 'FirstAidKit', 10, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (11, 0, '酒水饮料', 'Goblet', 11, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO category (id, parent_id, name, icon, sort, status, create_time, update_time) VALUES (12, 0, '地方小吃', 'Food', 12, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');

INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(1, 1, 1, '原阳黄金晴大米', '黄河水灌溉，当季新米，蒸饭满屋香', '/images/products/rice.jpg', '/images/products/rice.jpg', 39.90, 49.90, 500, 1280, '5kg', '河南原阳', '真空砖 5kg', '原阳地处黄河故道，日照充足、昼夜温差大。黄金晴米粒饱满，煮饭油亮软糯，冷饭不回生。', 1, 1, 0, '2026-11-10 09:00:00', '2026-11-10 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(2, 1, 1, '延津强筋小麦粉', '黄河故道优质麦，包饺子擀面条都筋道', '/images/products/flour.jpg', '/images/products/flour.jpg', 28.80, 35.00, 300, 860, '5kg', '河南延津', '5kg 装', '延津优质强筋小麦磨制，面筋含量高。适合家庭蒸馒头、擀面条、包饺子，麦香自然。', 1, 0, 0, '2026-11-10 09:10:00', '2026-11-10 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(3, 1, 1, '获嘉黑花生', '富硒黑皮小花生，越嚼越香', '/images/products/black-peanut.jpg', '/images/products/black-peanut.jpg', 19.90, 25.80, 260, 640, '500g', '河南获嘉', '500g 袋装', '获嘉黑花生颗粒小巧，种皮乌黑，炒制后香脆回甘，是办公室和茶桌旁的常备小食。', 1, 0, 1, '2026-11-18 09:20:00', '2026-11-18 09:20:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(4, 4, 2, '信阳毛尖明前茶', '浉河港核心产区，一芽一叶手工采', '/images/products/green-tea.jpg', '/images/products/green-tea.jpg', 168.00, 208.00, 120, 520, '125g', '河南信阳', '125g 罐装', '明前采摘，嫩芽匀整，汤色嫩绿明亮，入口鲜爽回甘。适合送礼，也适合日常细品。', 1, 1, 1, '2026-11-12 09:00:00', '2026-11-12 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(5, 4, 2, '信阳毛尖雨前口粮茶', '耐泡实惠，办公室日常茶', '/images/products/green-tea-box.jpg', '/images/products/green-tea-box.jpg', 88.00, 108.00, 200, 930, '250g', '河南信阳', '250g 袋装', '雨前采摘，条索紧结，栗香明显。耐泡度高，适合作为日常口粮茶。', 1, 0, 0, '2026-11-12 09:10:00', '2026-11-12 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(6, 2, 10, '太行山土蜂蜜', '深山百花蜜，自然成熟封盖取蜜', '/images/products/wildflower-honey.jpg', '/images/products/wildflower-honey.jpg', 69.00, 89.00, 180, 760, '500g', '河南修武', '500g 玻璃瓶', '太行山深处定点蜂场，百花蜜自然成熟，口感清甜带花香，可冲水、抹面包。', 1, 1, 1, '2026-11-13 09:00:00', '2026-11-13 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(7, 2, 2, '封丘金银花茶', '黄河滩区金银花，清润回甘', '/images/products/honeysuckle.jpg', '/images/products/honeysuckle.jpg', 45.00, 58.00, 220, 410, '100g', '河南封丘', '100g 罐装', '封丘金银花蕾饱满，低温烘干保留清香。热水冲泡，汤色清亮，适合日常饮用。', 1, 0, 0, '2026-11-13 09:10:00', '2026-11-13 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(8, 1, 3, '开封花生糕', '层层起酥，花生香浓不粘牙', '/images/products/peanut-cake.jpg', '/images/products/peanut-cake.jpg', 26.80, 32.00, 150, 980, '400g', '河南开封', '400g 盒装', '传统手工花生糕，选用本地花生与麦芽糖，层层叠压，入口酥松，甜度适中。', 1, 1, 0, '2026-11-14 09:00:00', '2026-11-14 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(9, 5, 4, '道口烧鸡', '老汤八味慢卤，开袋即食', '/images/products/roast-chicken.jpg', '/images/products/roast-chicken.jpg', 58.00, 68.00, 260, 2100, '700g', '河南滑县', '700g 真空装', '道口烧鸡老铺招牌产品，选用生长期麻鸡，八味香料老汤慢卤，色泽金黄，肉烂脱骨。', 1, 1, 0, '2026-11-15 09:00:00', '2026-11-15 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(10, 5, 4, '老汤卤鸡爪', '追剧下酒，胶质满满', '/images/products/chicken-feet.jpg', '/images/products/chicken-feet.jpg', 29.90, 36.00, 320, 1240, '500g', '河南滑县', '500g 袋装', '沿用烧鸡老汤卤制，鸡爪软糯入味，独立真空包装，开袋即食。', 1, 0, 0, '2026-11-15 09:10:00', '2026-11-15 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(11, 6, 6, '温县铁棍山药', '垆土地现挖，粉糯拉丝', '/images/products/yam.jpg', '/images/products/yam.jpg', 35.80, 45.00, 400, 1180, '2.5kg', '河南温县', '2.5kg 礼盒', '温县垆土地种植，条形紧实，蒸煮后粉糯细腻，适合煲汤、清蒸。', 1, 1, 0, '2026-11-16 09:00:00', '2026-11-16 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(12, 6, 10, '怀地黄养生茶', '怀药三宝，温和滋养', '/images/products/herbal-tea.jpg', '/images/products/herbal-tea.jpg', 59.00, 72.00, 160, 310, '15袋', '河南温县', '15 袋礼盒', '怀地黄搭配枸杞、红枣配伍成茶，独立茶包，冲泡方便，适合日常温养。', 1, 0, 1, '2026-11-19 09:00:00', '2026-11-19 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(13, 2, 5, '太行山野生香菇', '椴木生长，肉厚味浓', '/images/products/mushroom.jpg', '/images/products/mushroom.jpg', 42.00, 52.00, 140, 560, '250g', '河南修武', '250g 袋装', '太行山椴木香菇，自然晾晒，菌盖厚实，泡发后香气浓郁，炖鸡烧肉都合适。', 1, 0, 0, '2026-11-17 09:00:00', '2026-11-17 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(14, 2, 5, '太行山黑木耳', '秋耳小朵，泡发率高', '/images/products/wood-ear.jpg', '/images/products/wood-ear.jpg', 32.00, 39.00, 180, 480, '200g', '河南修武', '200g 袋装', '秋季采摘的小朵黑木耳，耳面乌黑有光，泡发率高，凉拌炒菜口感脆嫩。', 1, 0, 0, '2026-11-17 09:10:00', '2026-11-17 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(15, 1, 7, '原阳柿子醋', '古法酿造，酸香柔和', '/images/products/persimmon-vinegar.jpg', '/images/products/persimmon-vinegar.jpg', 22.80, 28.00, 200, 350, '500ml', '河南原阳', '500ml 瓶装', '选用成熟柿子古法发酵，酸味柔和带果香，凉拌、蘸食都合适。', 1, 0, 0, '2026-11-18 09:10:00', '2026-11-18 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(16, 2, 7, '封丘树莓果酱', '低糖慢熬，果肉看得见', '/images/products/raspberry-jam.jpg', '/images/products/raspberry-jam.jpg', 25.80, 32.00, 120, 260, '220g', '河南封丘', '220g 玻璃瓶', '封丘树莓鲜果低糖慢熬，保留果肉颗粒，抹面包、拌酸奶都合适。', 1, 0, 0, '2026-11-18 09:20:00', '2026-11-18 09:20:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(17, 4, 9, '汝瓷天青茶杯', '雨过天青云破处，单杯手作', '/images/products/celadon-cup.jpg', '/images/products/celadon-cup.jpg', 128.00, 158.00, 60, 180, '1只', '河南宝丰', '单杯礼盒', '汝瓷天青釉茶杯，开片自然，器型圆润。每只杯子釉色略有差异，适合日常品茶。', 1, 1, 1, '2026-11-20 09:00:00', '2026-11-20 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(18, 4, 8, '汴绣团扇', '一针一线绣出宋韵花鸟', '/images/products/embroidered-fan.jpg', '/images/products/embroidered-fan.jpg', 199.00, 239.00, 40, 95, '1把', '河南开封', '直径 24cm', '汴绣非遗手作团扇，真丝扇面，手工绣制花鸟纹样，附赠锦盒，适合收藏与送礼。', 1, 1, 1, '2026-11-21 09:00:00', '2026-11-21 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(19, 1, 12, '牛忠喜烧饼', '新乡老味道，酥层分明', '/images/products/shaobing.jpg', '/images/products/shaobing.jpg', 18.80, 22.00, 180, 720, '10个', '河南新乡', '10 个装', '新乡传统烧饼，外皮芝麻焦香，内里层次分明，微波加热后口感更佳。', 1, 0, 0, '2026-11-22 09:00:00', '2026-11-22 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(20, 1, 6, '延津沙地胡萝卜', '沙土种植，脆甜多汁', '/images/products/carrot.jpg', '/images/products/carrot.jpg', 9.90, 12.80, 500, 390, '2.5kg', '河南延津', '2.5kg 箱装', '黄河故道沙土地种植，胡萝卜色泽橙红，口感脆甜，适合榨汁、炖煮。', 1, 0, 0, '2026-11-22 09:10:00', '2026-11-22 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(21, 2, 12, '辉县山楂糕', '酸甜开胃，果香自然', '/images/products/hawthorn-cake.jpg', '/images/products/hawthorn-cake.jpg', 16.80, 21.00, 160, 330, '300g', '河南辉县', '300g 盒装', '太行山山楂鲜果打浆熬制，酸甜适中，不添加人工色素，饭后解腻。', 1, 0, 0, '2026-11-23 09:00:00', '2026-11-23 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(22, 5, 4, '卫辉杜记牛肉', '五香卤牛肉，纹理紧实', '/images/products/braised-beef.jpg', '/images/products/braised-beef.jpg', 49.90, 59.00, 120, 280, '300g', '河南卫辉', '300g 真空装', '传统五香卤制，牛肉纹理紧实，切片即食，也可做凉拌菜。', 1, 0, 1, '2026-11-24 09:00:00', '2026-11-24 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(23, 4, 2, '开封菊花茶', '汴梁菊花，朵大色黄', '/images/products/chrysanthemum-tea.jpg', '/images/products/chrysanthemum-tea.jpg', 36.00, 45.00, 240, 360, '80g', '河南开封', '80g 罐装', '开封岳家湖菊花，朵大瓣厚，热水冲泡后清香淡雅，适合搭配枸杞。', 1, 0, 0, '2026-11-25 09:00:00', '2026-11-25 09:00:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(24, 2, 7, '太行山核桃油', '冷榨核桃油，清香不腻', '/images/products/walnut-oil.jpg', '/images/products/walnut-oil.jpg', 79.00, 95.00, 90, 150, '500ml', '河南修武', '500ml 瓶装', '太行山核桃冷榨，油色清亮，适合凉拌、低温烹饪，也可直接滴入辅食。', 1, 0, 0, '2026-11-25 09:10:00', '2026-11-25 09:10:00');
INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, detail_images, price, original_price, stock, sales, unit, origin, spec, description, status, is_hot, is_new, create_time, update_time) VALUES
(25, 3, 9, '宋式点茶茶盏', '待审核商品：建盏与点茶文化体验套装', '/images/products/tenmoku-bowl.jpg', '/images/products/tenmoku-bowl.jpg', 158.00, 188.00, 30, 0, '1套', '河南开封', '茶盏+茶筅套装', '汴梁宋韵入驻后提交的第一件商品，包含茶盏、茶筅与点茶说明卡。', 0, 0, 1, '2026-12-06 15:00:00', '2026-12-06 15:00:00');

INSERT INTO banner (id, title, subtitle, image, link, sort, status, create_time, update_time) VALUES
(1, '把家乡的味道，寄给远方', '从中原粮仓到太行山间，甄选每一份真正的地方风物', '/images/products/hero-v2.jpg', '/products?sort=default', 1, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO banner (id, title, subtitle, image, link, sort, status, create_time, update_time) VALUES
(2, '一杯毛尖，喝到豫南春天', '浉河港核心产区，明前手工采制', '/images/products/tea-garden-v2.jpg', '/products?categoryId=2', 2, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');
INSERT INTO banner (id, title, subtitle, image, link, sort, status, create_time, update_time) VALUES
(3, '山货下山，赶一场冬日集市', '合作社直供，蜂蜜、菌菇、山药正当季', '/images/products/market-v2.jpg', '/products?sort=sales', 3, 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00');

INSERT INTO address (id, user_id, receiver_name, phone, province, city, district, detail, is_default, create_time, update_time) VALUES
(1, 3, '林小满', '13800000003', '河南省', '新乡市', '红旗区', '向阳路 88 号 3 栋 502', 1, '2026-11-03 10:30:00', '2026-11-03 10:30:00');
INSERT INTO address (id, user_id, receiver_name, phone, province, city, district, detail, is_default, create_time, update_time) VALUES
(2, 3, '林小满', '13800000003', '河南省', '郑州市', '金水区', '农业路 12 号院 2 单元 601', 0, '2026-11-03 10:35:00', '2026-11-03 10:35:00');
INSERT INTO address (id, user_id, receiver_name, phone, province, city, district, detail, is_default, create_time, update_time) VALUES
(3, 5, '赵一禾', '13800000005', '河南省', '洛阳市', '洛龙区', '开元大道 66 号 8 栋 1201', 1, '2026-11-05 12:10:00', '2026-11-05 12:10:00');

INSERT INTO cart_item (id, user_id, product_id, quantity, checked, create_time, update_time) VALUES (1, 3, 4, 1, 1, '2026-12-06 20:10:00', '2026-12-06 20:10:00');
INSERT INTO cart_item (id, user_id, product_id, quantity, checked, create_time, update_time) VALUES (2, 3, 13, 2, 1, '2026-12-06 20:12:00', '2026-12-06 20:12:00');
INSERT INTO cart_item (id, user_id, product_id, quantity, checked, create_time, update_time) VALUES (3, 3, 11, 1, 0, '2026-12-06 20:15:00', '2026-12-06 20:15:00');

INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, finish_time, create_time, update_time) VALUES
(1, 'XW202612011001', 3, 1, 66.70, 74.70, 8.00, 3, '林小满', '13800000003', '河南省新乡市红旗区向阳路 88 号 3 栋 502', '麻烦发顺丰', '2026-12-01 10:05:00', '2026-12-01 16:00:00', '2026-12-04 09:30:00', '2026-12-01 10:00:00', '2026-12-04 09:30:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, create_time, update_time) VALUES
(2, 'XW202612021002', 3, 2, 111.00, 111.00, 0.00, 2, '林小满', '13800000003', '河南省新乡市红旗区向阳路 88 号 3 栋 502', '蜂蜜请包装严实', '2026-12-02 09:20:00', '2026-12-03 08:30:00', '2026-12-02 09:15:00', '2026-12-03 08:30:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, create_time, update_time) VALUES
(3, 'XW202612031003', 5, 1, 37.60, 45.60, 8.00, 1, '赵一禾', '13800000005', '河南省洛阳市洛龙区开元大道 66 号 8 栋 1201', NULL, '2026-12-03 19:40:00', '2026-12-03 19:38:00', '2026-12-03 19:40:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, create_time, update_time) VALUES
(4, 'XW202612041004', 5, 4, 168.00, 168.00, 0.00, 0, '赵一禾', '13800000005', '河南省洛阳市洛龙区开元大道 66 号 8 栋 1201', '送人，请附贺卡', '2026-12-04 21:00:00', '2026-12-04 21:00:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, create_time, update_time) VALUES
(5, 'XW202612051005', 3, 5, 58.00, 66.00, 8.00, 5, '林小满', '13800000003', '河南省新乡市红旗区向阳路 88 号 3 栋 502', '想申请退款', '2026-12-05 11:10:00', '2026-12-05 15:30:00', '2026-12-05 11:05:00', '2026-12-05 18:00:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, finish_time, create_time, update_time) VALUES
(6, 'XW202612061006', 7, 2, 69.00, 69.00, 0.00, 3, '周远', '13800000007', '河南省郑州市中原区建设西路 20 号', NULL, '2026-12-06 08:50:00', '2026-12-06 14:00:00', '2026-12-06 20:00:00', '2026-12-06 08:45:00', '2026-12-06 20:00:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, create_time, update_time) VALUES
(7, 'XW202612071007', 5, 4, 199.00, 199.00, 0.00, 1, '赵一禾', '13800000005', '河南省洛阳市洛龙区开元大道 66 号 8 栋 1201', NULL, '2026-12-07 09:20:00', '2026-12-07 09:15:00', '2026-12-07 09:20:00');
INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, finish_time, create_time, update_time) VALUES
(8, 'XW202612071008', 3, 1, 48.70, 56.70, 8.00, 3, '林小满', '13800000003', '河南省郑州市金水区农业路 12 号院 2 单元 601', NULL, '2026-12-07 10:20:00', '2026-12-07 15:00:00', '2026-12-07 19:00:00', '2026-12-07 10:15:00', '2026-12-07 19:00:00');

INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (1, 1, 1, '原阳黄金晴大米', '/images/products/rice.jpg', 39.90, 1, 39.90, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (2, 1, 8, '开封花生糕', '/images/products/peanut-cake.jpg', 26.80, 1, 26.80, 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (3, 2, 6, '太行山土蜂蜜', '/images/products/wildflower-honey.jpg', 69.00, 1, 69.00, 1, '2026-12-02 09:15:00', '2026-12-02 09:15:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (4, 2, 13, '太行山野生香菇', '/images/products/mushroom.jpg', 42.00, 1, 42.00, 0, '2026-12-02 09:15:00', '2026-12-02 09:15:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (5, 3, 19, '牛忠喜烧饼', '/images/products/shaobing.jpg', 18.80, 2, 37.60, 0, '2026-12-03 19:38:00', '2026-12-03 19:38:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (6, 4, 4, '信阳毛尖明前茶', '/images/products/green-tea.jpg', 168.00, 1, 168.00, 0, '2026-12-04 21:00:00', '2026-12-04 21:00:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (7, 5, 9, '道口烧鸡', '/images/products/roast-chicken.jpg', 58.00, 1, 58.00, 0, '2026-12-05 11:05:00', '2026-12-05 11:05:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (8, 6, 6, '太行山土蜂蜜', '/images/products/wildflower-honey.jpg', 69.00, 1, 69.00, 1, '2026-12-06 08:45:00', '2026-12-06 08:45:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (9, 7, 18, '汴绣团扇', '/images/products/embroidered-fan.jpg', 199.00, 1, 199.00, 0, '2026-12-07 09:15:00', '2026-12-07 09:15:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (10, 8, 2, '延津强筋小麦粉', '/images/products/flour.jpg', 28.80, 1, 28.80, 0, '2026-12-07 10:15:00', '2026-12-07 10:15:00');
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal, reviewed, create_time, update_time) VALUES (11, 8, 3, '获嘉黑花生', '/images/products/black-peanut.jpg', 19.90, 1, 19.90, 0, '2026-12-07 10:15:00', '2026-12-07 10:15:00');

INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (1, 1, 'XW202612011001', 'PAY20261201100101', 74.70, 'MOCK', 1, '2026-12-01 10:05:00', '2026-12-01 10:05:00', '2026-12-01 10:05:00');
INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (2, 2, 'XW202612021002', 'PAY20261202100201', 111.00, 'MOCK', 1, '2026-12-02 09:20:00', '2026-12-02 09:20:00', '2026-12-02 09:20:00');
INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (3, 3, 'XW202612031003', 'PAY20261203100301', 45.60, 'MOCK', 1, '2026-12-03 19:40:00', '2026-12-03 19:40:00', '2026-12-03 19:40:00');
INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (4, 6, 'XW202612061006', 'PAY20261206100601', 69.00, 'MOCK', 1, '2026-12-06 08:50:00', '2026-12-06 08:50:00', '2026-12-06 08:50:00');
INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (5, 7, 'XW202612071007', 'PAY20261207100701', 199.00, 'MOCK', 1, '2026-12-07 09:20:00', '2026-12-07 09:20:00', '2026-12-07 09:20:00');
INSERT INTO payment_record (id, order_id, order_no, pay_no, amount, pay_type, status, pay_time, create_time, update_time) VALUES (6, 8, 'XW202612071008', 'PAY20261207100801', 56.70, 'MOCK', 1, '2026-12-07 10:20:00', '2026-12-07 10:20:00', '2026-12-07 10:20:00');

INSERT INTO logistics (id, order_id, company, tracking_no, status, create_time, update_time) VALUES (1, 1, '顺丰速运', 'SF1234567890123', '已签收', '2026-12-01 16:00:00', '2026-12-04 09:30:00');
INSERT INTO logistics (id, order_id, company, tracking_no, status, create_time, update_time) VALUES (2, 2, '中通快递', 'ZT9876543210987', '运输中', '2026-12-03 08:30:00', '2026-12-05 07:00:00');
INSERT INTO logistics (id, order_id, company, tracking_no, status, create_time, update_time) VALUES (3, 5, '圆通速递', 'YT5566778899001', '已发出', '2026-12-05 15:30:00', '2026-12-05 15:30:00');
INSERT INTO logistics (id, order_id, company, tracking_no, status, create_time, update_time) VALUES (4, 6, '中通快递', 'ZT2233445566778', '已签收', '2026-12-06 14:00:00', '2026-12-06 20:00:00');
INSERT INTO logistics (id, order_id, company, tracking_no, status, create_time, update_time) VALUES (5, 8, '顺丰速运', 'SF9988776655443', '已签收', '2026-12-07 15:00:00', '2026-12-07 19:00:00');

INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(1, 1, 1, 3, '林**', '/images/avatar/u1.svg', 5, '米粒很饱满，蒸出来油亮亮的，家里老人说像小时候的味道。', NULL, '感谢喜欢，新米上市还会给您留一袋。', '2026-12-04 10:00:00', '2026-12-04 10:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(2, 1, 8, 3, '林**', '/images/avatar/u1.svg', 5, '花生糕层层起酥，甜度刚好，配茶很合适。', NULL, NULL, '2026-12-04 10:05:00', '2026-12-04 10:05:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(3, 2, 6, 3, '林**', '/images/avatar/u1.svg', 5, '蜂蜜有淡淡的花香，冲水喝很舒服，包装也很仔细。', NULL, '谢谢认可，今年山花开得好，蜜也格外清甜。', '2026-12-05 09:00:00', '2026-12-05 09:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(4, 6, 6, 7, '周**', '/images/avatar/u3.svg', 4, '味道不错，物流再快一点就更好了。', NULL, NULL, '2026-12-06 21:00:00', '2026-12-06 21:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(5, NULL, 4, 3, '林**', '/images/avatar/u1.svg', 5, '毛尖很嫩，汤色清亮，喝完嘴里有回甘。', NULL, '明前茶数量不多，喜欢可以早点囤。', '2026-12-02 11:00:00', '2026-12-02 11:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(6, NULL, 9, 5, '赵**', '/images/avatar/u2.svg', 5, '烧鸡很入味，肉一撕就下来，真空包装也没有影响口感。', NULL, NULL, '2026-12-03 12:00:00', '2026-12-03 12:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(7, NULL, 13, 5, '赵**', '/images/avatar/u2.svg', 5, '香菇肉厚，泡发以后炖鸡特别香。', NULL, NULL, '2026-12-04 13:00:00', '2026-12-04 13:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(8, NULL, 18, 7, '周**', '/images/avatar/u3.svg', 5, '团扇绣工很细，包装也体面，送朋友很合适。', NULL, '谢谢喜欢汴绣，我们会继续把针脚做细。', '2026-12-05 14:00:00', '2026-12-05 14:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(9, NULL, 11, 5, '赵**', '/images/avatar/u2.svg', 5, '山药很粉，蒸着吃就有淡淡甜味。', NULL, NULL, '2026-12-06 10:00:00', '2026-12-06 10:00:00');
INSERT INTO review (id, order_id, product_id, user_id, user_name, avatar, rating, content, images, reply, create_time, update_time) VALUES
(10, NULL, 19, 3, '林**', '/images/avatar/u1.svg', 4, '烧饼芝麻很香，复烤一下更酥。', NULL, NULL, '2026-12-07 11:00:00', '2026-12-07 11:00:00');

INSERT INTO favorite (id, user_id, product_id, create_time, update_time) VALUES (1, 3, 4, '2026-12-02 11:10:00', '2026-12-02 11:10:00');
INSERT INTO favorite (id, user_id, product_id, create_time, update_time) VALUES (2, 3, 11, '2026-12-03 09:00:00', '2026-12-03 09:00:00');
INSERT INTO favorite (id, user_id, product_id, create_time, update_time) VALUES (3, 3, 17, '2026-12-04 09:00:00', '2026-12-04 09:00:00');
INSERT INTO favorite (id, user_id, product_id, create_time, update_time) VALUES (4, 5, 18, '2026-12-05 09:00:00', '2026-12-05 09:00:00');

INSERT INTO audit_record (id, target_type, target_id, target_name, auditor_id, auditor_name, result, remark, create_time, update_time) VALUES
(1, 'SHOP', 1, '豫北麦香坊', 1, '平台管理员', 1, '证照齐全，准予入驻', '2026-11-02 14:00:00', '2026-11-02 14:00:00');
INSERT INTO audit_record (id, target_type, target_id, target_name, auditor_id, auditor_name, result, remark, create_time, update_time) VALUES
(2, 'SHOP', 2, '太行山珍馆', 1, '平台管理员', 1, '合作社证明齐全，准予入驻', '2026-11-04 15:00:00', '2026-11-04 15:00:00');
INSERT INTO audit_record (id, target_type, target_id, target_name, auditor_id, auditor_name, result, remark, create_time, update_time) VALUES
(3, 'PRODUCT', 4, '信阳毛尖明前茶', 1, '平台管理员', 1, '产地证明与检测报告已核验', '2026-11-12 10:00:00', '2026-11-12 10:00:00');
