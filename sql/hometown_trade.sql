-- =====================================================================
-- 洛阳特色产品交易平台（洛邑风物）数据库脚本
-- 环境：MySQL 8.0 / utf8mb4
-- 说明：先创建数据库，再执行本脚本；脚本包含建表与演示数据
-- =====================================================================
DROP DATABASE IF EXISTS hometown_trade;
CREATE DATABASE hometown_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hometown_trade;

-- ---------------------------------------------------------------------
-- 1. 用户与角色（RBAC 基础三张表）
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户id',
    username    VARCHAR(32)  NOT NULL COMMENT '登录名',
    password    VARCHAR(64)  NOT NULL COMMENT 'SHA-256 加盐密码',
    nickname    VARCHAR(32)  NOT NULL COMMENT '昵称',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(64)  DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    role_code   VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER/SELLER/ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role_code)
) ENGINE = InnoDB COMMENT ='平台用户表';

CREATE TABLE sys_role (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    code   VARCHAR(16) NOT NULL COMMENT '角色编码',
    name   VARCHAR(32) NOT NULL COMMENT '角色名称',
    remark VARCHAR(128) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB COMMENT ='角色字典表';

CREATE TABLE sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE = InnoDB COMMENT ='用户角色关联表';

-- ---------------------------------------------------------------------
-- 2. 店铺与商品
-- ---------------------------------------------------------------------
CREATE TABLE shop (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    owner_id    BIGINT       NOT NULL COMMENT '店主用户id',
    name        VARCHAR(64)  NOT NULL COMMENT '店铺名称',
    logo        VARCHAR(255) DEFAULT NULL,
    province    VARCHAR(32)  NOT NULL COMMENT '省',
    city        VARCHAR(32)  NOT NULL COMMENT '市',
    address     VARCHAR(128) DEFAULT NULL COMMENT '详细地址',
    intro       VARCHAR(500) DEFAULT NULL COMMENT '店铺简介',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 待审核 1 正常 2 禁用',
    rating      DECIMAL(2,1) NOT NULL DEFAULT 5.0 COMMENT '店铺评分',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_owner (owner_id),
    KEY idx_status (status)
) ENGINE = InnoDB COMMENT ='商家店铺表';

CREATE TABLE category (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    parent_id BIGINT      NOT NULL DEFAULT 0 COMMENT '父分类，0 为一级分类',
    name      VARCHAR(32) NOT NULL,
    icon      VARCHAR(255) DEFAULT NULL,
    sort      INT         NOT NULL DEFAULT 0,
    status    TINYINT     NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
    PRIMARY KEY (id),
    KEY idx_parent (parent_id)
) ENGINE = InnoDB COMMENT ='商品分类表';

CREATE TABLE product (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    shop_id        BIGINT        NOT NULL,
    category_id    BIGINT        NOT NULL,
    name           VARCHAR(64)   NOT NULL COMMENT '商品名称',
    subtitle       VARCHAR(128)  DEFAULT NULL COMMENT '卖点副标题',
    main_image     VARCHAR(255)  DEFAULT NULL COMMENT '主图',
    price          DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '划线价',
    stock          INT           NOT NULL DEFAULT 0,
    sales          INT           NOT NULL DEFAULT 0,
    unit           VARCHAR(16)   NOT NULL DEFAULT '件' COMMENT '规格单位',
    origin         VARCHAR(64)   NOT NULL COMMENT '产地',
    description    TEXT          COMMENT '详情描述',
    status         TINYINT       NOT NULL DEFAULT 0 COMMENT '0 待审核 1 上架 2 下架 3 驳回',
    audit_remark   VARCHAR(255)  DEFAULT NULL COMMENT '审核意见',
    create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_shop (shop_id),
    KEY idx_category (category_id),
    KEY idx_status_sales (status, sales)
) ENGINE = InnoDB COMMENT ='商品表';

CREATE TABLE product_image (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    product_id BIGINT       NOT NULL,
    url        VARCHAR(255) NOT NULL,
    sort       INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_product (product_id)
) ENGINE = InnoDB COMMENT ='商品详情图';

-- ---------------------------------------------------------------------
-- 3. 交易链路：购物车 / 地址 / 订单 / 支付
-- ---------------------------------------------------------------------
CREATE TABLE cart (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    product_id  BIGINT   NOT NULL,
    quantity    INT      NOT NULL DEFAULT 1,
    checked     TINYINT  NOT NULL DEFAULT 1 COMMENT '1 选中 0 未选中',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE = InnoDB COMMENT ='购物车表';

CREATE TABLE address (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    receiver    VARCHAR(32)  NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    province    VARCHAR(32)  NOT NULL,
    city        VARCHAR(32)  NOT NULL,
    district    VARCHAR(32)  NOT NULL,
    detail      VARCHAR(128) NOT NULL,
    is_default  TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB COMMENT ='收货地址表';

CREATE TABLE orders (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    order_no         VARCHAR(32)   NOT NULL COMMENT '订单号',
    user_id          BIGINT        NOT NULL,
    shop_id          BIGINT        NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL COMMENT '商品总额',
    pay_amount       DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    freight          DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    status           TINYINT       NOT NULL DEFAULT 0 COMMENT '0待付款1待发货2待收货3已完成4已取消5退款中6已退款',
    receiver_name    VARCHAR(32)   NOT NULL,
    receiver_phone   VARCHAR(20)   NOT NULL,
    receiver_address VARCHAR(255)  NOT NULL,
    remark           VARCHAR(255)  DEFAULT NULL,
    pay_time         DATETIME      DEFAULT NULL,
    ship_time        DATETIME      DEFAULT NULL,
    finish_time      DATETIME      DEFAULT NULL,
    cancel_time      DATETIME      DEFAULT NULL,
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_status (user_id, status),
    KEY idx_shop_status (shop_id, status)
) ENGINE = InnoDB COMMENT ='订单主表';

CREATE TABLE order_item (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    order_id      BIGINT        NOT NULL,
    product_id    BIGINT        NOT NULL,
    product_name  VARCHAR(64)   NOT NULL,
    product_image VARCHAR(255)  DEFAULT NULL,
    price         DECIMAL(10,2) NOT NULL,
    quantity      INT           NOT NULL,
    subtotal      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE = InnoDB COMMENT ='订单明细表';

CREATE TABLE payment (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    order_id    BIGINT        NOT NULL,
    pay_no      VARCHAR(32)   NOT NULL COMMENT '支付流水号',
    channel     VARCHAR(16)   NOT NULL DEFAULT 'MOCK' COMMENT '支付渠道',
    amount      DECIMAL(10,2) NOT NULL,
    status      TINYINT       NOT NULL DEFAULT 1 COMMENT '1 成功 0 失败',
    pay_time    DATETIME      DEFAULT NULL,
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pay_no (pay_no),
    KEY idx_order (order_id)
) ENGINE = InnoDB COMMENT ='支付流水表';

-- ---------------------------------------------------------------------
-- 4. 评价与收藏
-- ---------------------------------------------------------------------
CREATE TABLE review (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    order_id    BIGINT       NOT NULL,
    product_id  BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    rating      TINYINT      NOT NULL DEFAULT 5,
    content     VARCHAR(500) NOT NULL,
    images      VARCHAR(1000) DEFAULT NULL,
    reply       VARCHAR(500) DEFAULT NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_product (order_id, product_id),
    KEY idx_product (product_id)
) ENGINE = InnoDB COMMENT ='商品评价表';

CREATE TABLE favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    product_id  BIGINT   NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE = InnoDB COMMENT ='商品收藏表';

-- =====================================================================
-- 演示数据
-- 统一密码：买家/商家 123456，管理员 admin123
-- =====================================================================
INSERT INTO sys_role (id, code, name, remark) VALUES
 (1, 'USER', '买家', '浏览、下单、评价'),
 (2, 'SELLER', '商家', '开店、发布商品、发货'),
 (3, 'ADMIN', '平台管理员', '审核、监管、统计');

INSERT INTO sys_user (id, username, password, nickname, phone, avatar, role_code, status) VALUES
 (1, 'admin',    '85534e04390dd30304e34bdd9c7343bc45e7fb0ed704b47c0628c4da87863d9e', '平台管理员', '13800000000', '/images/avatar-admin.png', 'ADMIN', 1),
 (2, 'buyer01',  '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '张小雨', '13711112222', '/images/avatar-1.png', 'USER', 1),
 (3, 'buyer02',  '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '李明', '13733334444', '/images/avatar-2.png', 'USER', 1),
 (4, 'seller01', '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '王掌柜', '13900001111', '/images/avatar-3.png', 'SELLER', 1),
 (5, 'seller02', '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '李师傅', '13900002222', '/images/avatar-4.png', 'SELLER', 1),
 (6, 'seller03', '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '河洛农家', '13900003333', '/images/avatar-5.png', 'SELLER', 1),
 (7, 'seller04', '362738bd05d8dcc59dd2417e72779a6319fbc5dacf6abb40ee340c5c55e12fd3', '牡丹瓷匠', '13900004444', '/images/avatar-6.png', 'SELLER', 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES (1,3),(2,1),(3,1),(4,2),(5,2),(6,2),(7,2);

INSERT INTO shop (id, owner_id, name, logo, province, city, address, intro, status, rating) VALUES
 (1, 4, '河洛风物直营店', '/images/shop-1.jpg', '河南', '洛阳', '洛龙区开元大道 288 号河洛商埠 6 号', '牡丹花茶产区直采，连翘叶茶合作社联营，河洛风物一站购齐，假一赔三。', 1, 4.9),
 (2, 5, '老城牡丹香斋', '/images/shop-2.jpg', '河南', '洛阳', '老城区丽景门西大街 18 号', '传承四代的中原点心手作，牡丹饼现烤现发，不添加防腐剂。', 1, 4.8),
 (3, 6, '河洛农家优选', '/images/shop-3.jpg', '河南', '洛阳', '洛宁县永宁大道 36 号', '洛宁、伊川、汝阳产地直发，从田间到餐桌不超过 7 天，可查溯源地块。', 1, 4.7),
 (4, 7, '牡丹瓷·河洛工坊', '/images/shop-4.jpg', '河南', '洛阳', '老城区洛邑古城 8 号院', '牡丹瓷烧制非遗工坊，白瓷为胎手工塑花，单只手作。', 0, 5.0);

INSERT INTO category (id, parent_id, name, sort, status) VALUES
 (1, 0, '茶叶冲饮', 1, 1),
 (2, 0, '粮油米面', 2, 1),
 (3, 0, '熟食腊味', 3, 1),
 (4, 0, '果蔬生鲜', 4, 1),
 (5, 0, '糕点零食', 5, 1),
 (6, 0, '手作文创', 6, 1),
 (7, 0, '山珍干货', 7, 1),
 (11, 1, '绿茶', 1, 1),
 (12, 1, '花草茶', 2, 1),
 (21, 2, '小米杂粮', 1, 1),
 (22, 2, '面粉粉条', 2, 1),
 (41, 4, '新鲜水果', 1, 1),
 (42, 4, '时令蔬菜', 2, 1);

INSERT INTO product (id, shop_id, category_id, name, subtitle, main_image, price, original_price, stock, sales, unit, origin, description, status, create_time) VALUES
 (1, 1, 12, '洛阳牡丹全花茶 特级礼盒', '整朵入杯 · 头茬花蕾', '/images/p01.jpg', 168.00, 238.00, 120, 356, '500g', '河南·洛阳',
  '选取洛阳牡丹花田头茬花蕾，整朵低温烘焙锁香，汤色淡金透亮，入口花香柔和。建议 80℃ 水温冲泡，可续水 3 次。礼盒装适合作为洛阳伴手礼。', 1, NOW() - INTERVAL 40 DAY),
 (2, 1, 12, '洛宁连翘叶茶', '霜后采叶 · 古法炒制', '/images/p02.jpg', 45.00, 65.00, 80, 96, '100g', '河南·洛阳·洛宁',
  '连翘叶产自伏牛山余脉海拔 800 米坡地，霜降后采摘，古法炒制去青气。汤色黄绿明亮，微甜回甘，适合久坐办公、熬夜人群。', 1, NOW() - INTERVAL 32 DAY),
 (3, 2, 5, '洛阳牡丹饼 现烤礼盒', '现烤现发 · 6 枚礼盒装', '/images/p03.jpg', 39.90, 59.00, 200, 812, '6枚', '河南·洛阳',
  '以洛阳牡丹花瓣入馅，酥皮 18 层，低温慢烤。收到后烤箱 150℃ 复烤 3 分钟，风味最佳。礼盒装适合作为伴手礼。', 1, NOW() - INTERVAL 28 DAY),
 (4, 2, 5, '武皇牡丹酥 低糖款', '牡丹花酱入酥 · 减糖三成', '/images/p04.jpg', 26.80, 36.00, 150, 233, '300g', '河南·洛阳',
  '以牡丹花酱调馅，配比减糖 30%，入口绵密不腻，配茶更佳。独立小包装，方便携带。', 1, NOW() - INTERVAL 26 DAY),
 (5, 3, 3, '洛阳水席 连汤肉片 方便装', '老汤底料 · 8 分钟还原堂食', '/images/p05.jpg', 68.00, 88.00, 60, 421, '2人份', '河南·洛阳',
  '洛阳水席名菜方便装，老汤底料复刻堂食风味，配料含玉兰片、木耳、肉片。水煮 8 分钟即成，酸辣开胃，在家还原一桌水席。', 1, NOW() - INTERVAL 24 DAY),
 (6, 3, 21, '伊川小米 石磨新米', '伊河灌溉 · 米油厚', '/images/p06.jpg', 59.90, 79.00, 300, 640, '5kg', '河南·洛阳·伊川',
  '伊川小米由黄河支流伊河灌溉，昼夜温差大，米粒金黄油亮。石磨低速碾米保留胚芽，熬粥上层结皮，米香浓郁。', 1, NOW() - INTERVAL 22 DAY),
 (7, 3, 22, '汝阳手工红薯粉条', '无明矾 · 久煮不烂', '/images/p07.jpg', 28.00, 39.00, 180, 187, '1kg', '河南·洛阳·汝阳',
  '汝阳红薯纯淀粉手工漏粉，自然晾晒，不添加明矾。炖菜、凉拌、涮锅皆宜，提前温水泡发 20 分钟口感更佳。', 1, NOW() - INTERVAL 20 DAY),
 (8, 3, 41, '洛宁上戈苹果 高山果园', '海拔 900 米 · 脆甜多汁', '/images/p08.jpg', 49.90, 69.00, 90, 275, '5kg', '河南·洛阳·洛宁',
  '上戈乡果园海拔 900 米，昼夜温差 12℃ 以上，糖度可达 15 度。果园现摘现发，单果约 200g。', 1, NOW() - INTERVAL 18 DAY),
 (9, 3, 42, '嵩县佛手山药', '垆土种植 · 粉糯细腻', '/images/p09.jpg', 89.00, 118.00, 40, 132, '3kg', '河南·洛阳·嵩县',
  '嵩县佛手山药垆土种植，条形如掌、毛须多，蒸煮后粉糯甘甜。建议戴手套削皮，避免黏液刺激皮肤。', 1, NOW() - INTERVAL 16 DAY),
 (10, 4, 6, '牡丹瓷 白瓷茶杯', '非遗手作 · 单只装', '/images/p10.jpg', 128.00, 168.00, 30, 18, '只', '河南·洛阳',
  '牡丹瓷烧制技艺非遗传承人监制，白瓷为胎手工塑花，杯口圆润。单只容量 80ml，适合品茶、办公饮水。', 0, NOW() - INTERVAL 3 DAY),
 (11, 3, 7, '新安牛心柿饼', '霜降吊晒 · 自然上霜', '/images/p11.jpg', 32.00, 45.00, 100, 76, '400g', '河南·洛阳·新安',
  '牛心柿饼霜降后吊晒自然上霜，肉质橙红透亮，软糯流心。独立包装，配茶解馋。', 1, NOW() - INTERVAL 14 DAY),
 (12, 2, 5, '洛阳老八件 传统糕点', '八样合集 · 层层酥脆', '/images/p12.jpg', 19.90, 28.00, 220, 305, '400g', '河南·洛阳',
  '洛阳传统名点合集，含蜜三刀、马蹄酥等八样，层层酥脆，入口即化，甜而不腻。独立切块包装，配茶解馋。', 1, NOW() - INTERVAL 12 DAY);

INSERT INTO product_image (product_id, url, sort) VALUES
 (1, '/images/p01.jpg', 0), (1, '/images/p01-2.jpg', 1),
 (3, '/images/p03.jpg', 0), (3, '/images/p03-2.jpg', 1),
 (5, '/images/p05.jpg', 0), (5, '/images/p05-2.jpg', 1),
 (6, '/images/p06.jpg', 0), (6, '/images/p06-2.jpg', 1);

INSERT INTO address (id, user_id, receiver, phone, province, city, district, detail, is_default) VALUES
 (1, 2, '张小雨', '13711112222', '河南', '洛阳', '洛龙区', '开元大道 288 号河洛商埠公寓 6 栋 302', 1),
 (2, 2, '张小雨', '13711112222', '河南', '郑州', '金水区', '农业路 66 号 2 单元 1803', 0),
 (3, 3, '李明', '13733334444', '河南', '洛阳', '涧西区', '中州西路 128 号院 5 栋 601', 1);

INSERT INTO cart (id, user_id, product_id, quantity, checked) VALUES
 (1, 2, 6, 1, 1),
 (2, 2, 3, 2, 1),
 (3, 3, 1, 1, 1);

INSERT INTO orders (id, order_no, user_id, shop_id, total_amount, pay_amount, freight, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, finish_time, create_time) VALUES
 (1, 'HT20261201100001', 2, 1, 258.00, 258.00, 0.00, 3, '张小雨', '13711112222', '河南洛阳洛龙区开元大道 288 号河洛商埠公寓 6 栋 302', '麻烦用礼盒包装', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 6 DAY),
 (2, 'HT20261204100002', 2, 3, 68.00, 74.00, 6.00, 2, '张小雨', '13711112222', '河南洛阳洛龙区开元大道 288 号河洛商埠公寓 6 栋 302', NULL, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY, NULL, NOW() - INTERVAL 3 DAY),
 (3, 'HT20261207100003', 2, 2, 39.90, 45.90, 6.00, 0, '张小雨', '13711112222', '河南洛阳洛龙区开元大道 288 号河洛商埠公寓 6 栋 302', NULL, NULL, NULL, NULL, NOW() - INTERVAL 2 HOUR);

INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity, subtotal) VALUES
 (1, 1, '洛阳牡丹全花茶 特级礼盒', '/images/p01.jpg', 168.00, 1, 168.00),
 (1, 2, '洛宁连翘叶茶', '/images/p02.jpg', 45.00, 2, 90.00),
 (2, 5, '洛阳水席 连汤肉片 方便装', '/images/p05.jpg', 68.00, 1, 68.00),
 (3, 3, '洛阳牡丹饼 现烤礼盒', '/images/p03.jpg', 39.90, 1, 39.90);

INSERT INTO payment (order_id, pay_no, channel, amount, status, pay_time) VALUES
 (1, 'PAY2026120100001', 'MOCK', 258.00, 1, NOW() - INTERVAL 6 DAY),
 (2, 'PAY2026120400002', 'MOCK', 68.00, 1, NOW() - INTERVAL 3 DAY);

INSERT INTO review (order_id, product_id, user_id, rating, content, reply, create_time) VALUES
 (1, 1, 2, 5, '花茶整朵冲泡很好看，汤色淡金，花香柔和，泡到第三泡还有味道，家里长辈说比超市买的香。', '谢谢认可，头茬花蕾产量少，喜欢可以囤一点放冰箱冷藏~', NOW() - INTERVAL 1 DAY);

INSERT INTO favorite (user_id, product_id) VALUES (2, 3), (2, 5), (3, 1);

-- 数据校验
SELECT '用户' AS 表名, COUNT(*) AS 数量 FROM sys_user
UNION ALL SELECT '店铺', COUNT(*) FROM shop
UNION ALL SELECT '商品', COUNT(*) FROM product
UNION ALL SELECT '订单', COUNT(*) FROM orders;