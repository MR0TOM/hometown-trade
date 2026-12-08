### sys_user（平台用户表）

记录数：7

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | 用户id | auto_increment |
| username | varchar(32) | NO | UNI | - | 登录名 | - |
| password | varchar(64) | NO | - | - | SHA-256 加盐密码 | - |
| nickname | varchar(32) | NO | - | - | 昵称 | - |
| phone | varchar(20) | YES | - | - | 手机号 | - |
| email | varchar(64) | YES | - | - | 邮箱 | - |
| avatar | varchar(255) | YES | - | - | 头像地址 | - |
| role_code | varchar(16) | NO | MUL | USER | 角色：USER/SELLER/ADMIN | - |
| status | tinyint | NO | - | 1 | 1 正常 0 禁用 | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### sys_role（角色字典表）

记录数：3

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| code | varchar(16) | NO | UNI | - | 角色编码 | - |
| name | varchar(32) | NO | - | - | 角色名称 | - |
| remark | varchar(128) | YES |

### sys_user_role（用户角色关联表）

记录数：7

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| user_id | bigint | NO | MUL | - | - | - |
| role_id | bigint | NO |

### shop（商家店铺表）

记录数：4

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| owner_id | bigint | NO | UNI | - | 店主用户id | - |
| name | varchar(64) | NO | - | - | 店铺名称 | - |
| logo | varchar(255) | YES | - | - | - | - |
| province | varchar(32) | NO | - | - | 省 | - |
| city | varchar(32) | NO | - | - | 市 | - |
| address | varchar(128) | YES | - | - | 详细地址 | - |
| intro | varchar(500) | YES | - | - | 店铺简介 | - |
| status | tinyint | NO | MUL | 0 | 0 待审核 1 正常 2 禁用 | - |
| rating | decimal(2,1) | NO | - | 5.0 | 店铺评分 | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### category（商品分类表）

记录数：13

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| parent_id | bigint | NO | MUL | 0 | 父分类，0 为一级分类 | - |
| name | varchar(32) | NO | - | - | - | - |
| icon | varchar(255) | YES | - | - | - | - |
| sort | int | NO | - | 0 | - | - |
| status | tinyint | NO | - | 1 | 1 启用 0 停用 |

### product（商品表）

记录数：12

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| shop_id | bigint | NO | MUL | - | - | - |
| category_id | bigint | NO | MUL | - | - | - |
| name | varchar(64) | NO | - | - | 商品名称 | - |
| subtitle | varchar(128) | YES | - | - | 卖点副标题 | - |
| main_image | varchar(255) | YES | - | - | 主图 | - |
| price | decimal(10,2) | NO | - | - | 售价 | - |
| original_price | decimal(10,2) | YES | - | - | 划线价 | - |
| stock | int | NO | - | 0 | - | - |
| sales | int | NO | - | 0 | - | - |
| unit | varchar(16) | NO | - | 件 | 规格单位 | - |
| origin | varchar(64) | NO | - | - | 产地 | - |
| description | text | YES | - | - | 详情描述 | - |
| status | tinyint | NO | MUL | 0 | 0 待审核 1 上架 2 下架 3 驳回 | - |
| audit_remark | varchar(255) | YES | - | - | 审核意见 | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### product_image（商品详情图）

记录数：8

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| product_id | bigint | NO | MUL | - | - | - |
| url | varchar(255) | NO | - | - | - | - |
| sort | int | NO | - | 0 |

### cart（购物车表）

记录数：3

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| user_id | bigint | NO | MUL | - | - | - |
| product_id | bigint | NO | - | - | - | - |
| quantity | int | NO | - | 1 | - | - |
| checked | tinyint | NO | - | 1 | 1 选中 0 未选中 | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### address（收货地址表）

记录数：3

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| user_id | bigint | NO | MUL | - | - | - |
| receiver | varchar(32) | NO | - | - | - | - |
| phone | varchar(20) | NO | - | - | - | - |
| province | varchar(32) | NO | - | - | - | - |
| city | varchar(32) | NO | - | - | - | - |
| district | varchar(32) | NO | - | - | - | - |
| detail | varchar(128) | NO | - | - | - | - |
| is_default | tinyint | NO | - | 0 | - | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### orders（订单主表）

记录数：6

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| order_no | varchar(32) | NO | UNI | - | 订单号 | - |
| user_id | bigint | NO | MUL | - | - | - |
| shop_id | bigint | NO | MUL | - | - | - |
| total_amount | decimal(10,2) | NO | - | - | 商品总额 | - |
| pay_amount | decimal(10,2) | NO | - | - | 实付金额 | - |
| freight | decimal(10,2) | NO | - | 0.00 | 运费 | - |
| status | tinyint | NO | - | 0 | 0待付款1待发货2待收货3已完成4已取消5退款中6已退款 | - |
| receiver_name | varchar(32) | NO | - | - | - | - |
| receiver_phone | varchar(20) | NO | - | - | - | - |
| receiver_address | varchar(255) | NO | - | - | - | - |
| remark | varchar(255) | YES | - | - | - | - |
| pay_time | datetime | YES | - | - | - | - |
| ship_time | datetime | YES | - | - | - | - |
| finish_time | datetime | YES | - | - | - | - |
| cancel_time | datetime | YES | - | - | - | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
| update_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED on update CURRENT_TIMESTAMP |

### order_item（订单明细表）

记录数：7

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| order_id | bigint | NO | MUL | - | - | - |
| product_id | bigint | NO | - | - | - | - |
| product_name | varchar(64) | NO | - | - | - | - |
| product_image | varchar(255) | YES | - | - | - | - |
| price | decimal(10,2) | NO | - | - | - | - |
| quantity | int | NO | - | - | - | - |
| subtotal | decimal(10,2) | NO |

### payment（支付流水表）

记录数：3

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| order_id | bigint | NO | MUL | - | - | - |
| pay_no | varchar(32) | NO | UNI | - | 支付流水号 | - |
| channel | varchar(16) | NO | - | MOCK | 支付渠道 | - |
| amount | decimal(10,2) | NO | - | - | - | - |
| status | tinyint | NO | - | 1 | 1 成功 0 失败 | - |
| pay_time | datetime | YES | - | - | - | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |

### review（商品评价表）

记录数：1

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| order_id | bigint | NO | MUL | - | - | - |
| product_id | bigint | NO | MUL | - | - | - |
| user_id | bigint | NO | - | - | - | - |
| rating | tinyint | NO | - | 5 | - | - |
| content | varchar(500) | NO | - | - | - | - |
| images | varchar(1000) | YES | - | - | - | - |
| reply | varchar(500) | YES | - | - | - | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |

### favorite（商品收藏表）

记录数：3

| 字段 | 类型 | 允许空 | 键 | 默认值 | 说明 | 附加 |
| --- | --- | --- | --- | --- | --- | --- |
| id | bigint | NO | PRI | - | - | auto_increment |
| user_id | bigint | NO | MUL | - | - | - |
| product_id | bigint | NO | - | - | - | - |
| create_time | datetime | NO | - | CURRENT_TIMESTAMP | - | DEFAULT_GENERATED |
