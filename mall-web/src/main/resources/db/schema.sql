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
