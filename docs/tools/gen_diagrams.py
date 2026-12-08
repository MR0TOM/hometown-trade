# -*- coding: utf-8 -*-
"""生成 Mermaid 图源与预览 HTML（用例图、核心业务流程图、ER 图、架构图、状态机）。"""
import json
import os

DOCS = r"D:\term_end\Prj01.2\hometown-trade\docs"
OUT = os.path.join(DOCS, "diagrams")
os.makedirs(OUT, exist_ok=True)

DIAGRAMS = {}

DIAGRAMS["01-usecase"] = """
graph LR
  buyer([买家])
  seller([商家])
  admin([管理员])

  subgraph 洛邑风物 - 洛阳特色产品交易平台
    u1(浏览首页与分类)
    u2(搜索与筛选商品)
    u3(查看商品/店铺详情)
    u4(购物车管理)
    u5(下单支付)
    u6(订单跟踪与确认收货)
    u7(评价与收藏)
    u8(维护收货地址)
    u9(入驻开店)
    u10(商品上架维护)
    u11(订单发货处理)
    u12(评价回复)
    u13(经营数据看板)
    u14(店铺与商品审核)
    u15(用户与订单管理)
    u16(分类体系维护)
    u17(退款处理)
  end

  buyer --> u1
  buyer --> u2
  buyer --> u3
  buyer --> u4
  buyer --> u5
  buyer --> u6
  buyer --> u7
  buyer --> u8
  u5 -.包含.-> u6

  seller --> u9
  seller --> u10
  seller --> u11
  seller --> u12
  seller --> u13
  u10 -.包含.-> u14

  admin --> u14
  admin --> u15
  admin --> u16
  admin --> u17
"""

DIAGRAMS["02-flow-order"] = """
flowchart TD
  A([买家在购物车勾选商品]) --> B[点击去结算]
  B --> C[填写/选择收货地址<br/>并核对费用明细]
  C --> D{是否已登录}
  D -- 否 --> D1[跳转登录页]
  D1 --> C
  D -- 是 --> E[POST /api/orders 提交订单]
  E --> F[按店铺拆单<br/>生成订单主表与明细]
  F --> G[扣减商品库存<br/>累加销量]
  G --> H[清空已结算购物车行]
  H --> I[计算运费：满 99 包邮，否则 6 元]
  I --> J[订单状态 0 待付款]
  J --> K{是否立即支付}
  K -- 是 --> L[POST /api/orders/id/pay]
  L --> M[写入支付流水<br/>订单状态 1 待发货]
  K -- 否 --> N[24 小时未支付自动取消]
  M --> O([进入订单详情等待商家发货])
  N --> P[订单状态 4 已取消]
"""

DIAGRAMS["03-flow-ship"] = """
flowchart TD
  A([商家登录商家工作台]) --> B[进入订单处理页]
  B --> C[按状态筛选待发货订单]
  C --> D[查看订单详情抽屉<br/>核对收货信息与商品]
  D --> E{库存与地址是否可用}
  E -- 否 --> E1[联系买家修改地址<br/>或申请退款]
  E -- 是 --> F[点击发货按钮]
  F --> G[POST /api/seller/orders/id/ship]
  G --> H{校验订单归属与状态}
  H -- 不通过 --> H1[返回业务异常提示]
  H -- 通过 --> I[订单状态 1 变为 2 待收货<br/>记录 ship_time]
  I --> J[买家收到货后点击确认收货]
  J --> K[订单状态 3 已完成]
  K --> L[买家对商品评价]
  L --> M[商家在评价回复页回复]
  M --> N([交易闭环完成])
"""

DIAGRAMS["04-flow-refund"] = """
flowchart TD
  A([买家在订单详情发起退款]) --> B{订单当前状态}
  B -- 待付款 --> B1[直接取消订单<br/>状态置 4]
  B -- 待发货或待收货 --> C[订单状态置 5 退款中]
  C --> D[管理员在订单管理看到退款申请]
  D --> E{审核退款}
  E -- 驳回 --> E1[订单回退至原状态<br/>通知买家]
  E -- 同意 --> F[POST /api/admin/orders/id/refund]
  F --> G[写入退款支付流水<br/>订单状态置 6 已退款]
  G --> H[回补商品库存]
  H --> I([退款完成，买家可在订单列表查看])
"""

DIAGRAMS["05-flow-audit"] = """
flowchart TD
  A([商家提交商品]) --> B[商品状态 0 待审核]
  B --> C[管理员在商品审核页查看]
  C --> D{审核结论}
  D -- 通过 --> E[状态置 1 上架<br/>买家可搜索到]
  D -- 驳回 --> F[状态置 3 驳回<br/>写入 audit_remark 驳回原因]
  F --> G[商家在商品管理看到驳回说明]
  G --> H[修改主图、产地、价格后重新提交]
  H --> B
  E --> I{商家后续操作}
  I -- 下架 --> J[状态置 2 下架<br/>前台不可见]
  I -- 售罄 --> K[库存为 0 自动禁止下单]
  J --> L[重新上架需再次提交审核]
  L --> B
"""

DIAGRAMS["06-er"] = """
erDiagram
  SYS_USER ||--o{ SHOP : "开店"
  SYS_USER ||--o{ ADDRESS : "维护"
  SYS_USER ||--o{ CART : "加购"
  SYS_USER ||--o{ ORDERS : "下单"
  SYS_USER ||--o{ FAVORITE : "收藏"
  SYS_USER ||--o{ REVIEW : "评价"
  SYS_USER ||--o{ SYS_USER_ROLE : "拥有"
  SYS_ROLE ||--o{ SYS_USER_ROLE : "分配给"
  SHOP ||--o{ PRODUCT : "上架"
  SHOP ||--o{ ORDERS : "承接"
  CATEGORY ||--o{ PRODUCT : "归类"
  CATEGORY ||--o{ CATEGORY : "父子"
  PRODUCT ||--o{ PRODUCT_IMAGE : "详情图"
  PRODUCT ||--o{ CART : "被加购"
  PRODUCT ||--o{ ORDER_ITEM : "成交"
  PRODUCT ||--o{ REVIEW : "被评价"
  PRODUCT ||--o{ FAVORITE : "被收藏"
  ORDERS ||--o{ ORDER_ITEM : "包含"
  ORDERS ||--o{ PAYMENT : "支付流水"
  ORDERS ||--o{ REVIEW : "关联评价"

  SYS_USER {
    bigint id PK
    varchar username
    varchar password
    varchar nickname
    varchar role_code
    tinyint status
  }
  SHOP {
    bigint id PK
    bigint owner_id FK
    varchar name
    varchar province
    varchar city
    varchar intro
    tinyint status
  }
  PRODUCT {
    bigint id PK
    bigint shop_id FK
    bigint category_id FK
    varchar name
    decimal price
    int stock
    int sales
    varchar origin
    tinyint status
  }
  ORDERS {
    bigint id PK
    varchar order_no
    bigint user_id FK
    bigint shop_id FK
    decimal total_amount
    decimal pay_amount
    decimal freight
    tinyint status
  }
  ORDER_ITEM {
    bigint id PK
    bigint order_id FK
    bigint product_id FK
    decimal price
    int quantity
    decimal subtotal
  }
  PAYMENT {
    bigint id PK
    bigint order_id FK
    varchar pay_no
    decimal amount
    tinyint pay_type
    tinyint status
  }
  REVIEW {
    bigint id PK
    bigint order_id FK
    bigint product_id FK
    bigint user_id FK
    tinyint rating
    varchar content
    varchar reply
  }
  CART {
    bigint id PK
    bigint user_id FK
    bigint product_id FK
    int quantity
    tinyint checked
  }
  FAVORITE {
    bigint id PK
    bigint user_id FK
    bigint product_id FK
  }
  ADDRESS {
    bigint id PK
    bigint user_id FK
    varchar receiver_name
    varchar receiver_phone
    varchar detail
    tinyint is_default
  }
  CATEGORY {
    bigint id PK
    bigint parent_id
    varchar name
    int sort
  }
  PRODUCT_IMAGE {
    bigint id PK
    bigint product_id FK
    varchar image_url
    int sort
  }
  SYS_ROLE {
    bigint id PK
    varchar role_code
    varchar role_name
  }
  SYS_USER_ROLE {
    bigint id PK
    bigint user_id FK
    bigint role_id FK
  }
"""

DIAGRAMS["07-arch"] = """
flowchart LR
  subgraph 客户端
    PC[浏览器 / 移动端 H5]
  end
  subgraph 前端 SPA
    V[Vue 3 + Vite]
    P[Pinia 状态]
    E[Element Plus 组件]
    R[Vue Router hash 模式]
  end
  subgraph 网关与安全
    N[Nginx 静态资源与反向代理]
    J[JWT 拦截器 / 角色注解]
  end
  subgraph 后端 Spring Boot 3
    C[Controller 层]
    S[Service 业务层]
    D[DAO MyBatis-Plus]
    X[全局异常 / 统一返回 R]
  end
  subgraph 数据与文件
    M[(MySQL 8 十四张表)]
    F[/本地 upload 目录/]
    K[(本地缓存 Caffeine 风格实现)]
  end

  PC --> V
  V --> P
  V --> E
  V --> R
  V -- Axios /api --> N
  N --> J
  J --> C
  C --> S
  S --> D
  D --> M
  S --> F
  S --> K
  C --> X
"""

DIAGRAMS["08-order-state"] = """
stateDiagram-v2
  [*] --> 待付款: 提交订单
  待付款 --> 待发货: 支付成功
  待付款 --> 已取消: 超时未付 / 主动取消
  待发货 --> 待收货: 商家发货
  待收货 --> 已完成: 确认收货
  待发货 --> 退款中: 申请退款
  待收货 --> 退款中: 申请退款
  退款中 --> 已退款: 管理员同意
  退款中 --> 待发货: 驳回退款
  已取消 --> [*]
  已完成 --> [*]
  已退款 --> [*]
"""

HTML = """<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="../tools/mermaid.min.js"></script>
<style>
  html, body {{ margin:0; padding:0; background:#ffffff; }}
  body {{ display:inline-block; padding:26px 30px; zoom:1.7; }}
  .mermaid {{ font-family:"Microsoft YaHei","PingFang SC",sans-serif; }}
</style>
</head>
<body>
<div class="mermaid">
{code}
</div>
<script>
  mermaid.initialize({{
    startOnLoad: true,
    theme: "base",
    securityLevel: "loose",
    themeVariables: {{
      fontFamily: "Microsoft YaHei, PingFang SC, sans-serif",
      fontSize: "19px",
      primaryColor: "#eef4ef",
      primaryTextColor: "#20342b",
      primaryBorderColor: "#2f6b4f",
      lineColor: "#6b7d72",
      secondaryColor: "#faf6ee",
      tertiaryColor: "#ffffff"
    }},
    flowchart: {{ curve: "basis", nodeSpacing: 40, rankSpacing: 58, padding: 12, useMaxWidth: false }},
    er: {{ entityPadding: 14, minEntityWidth: 150, useMaxWidth: false }},
    themeCSS: ".node rect, .node polygon {{ rx: 8; }} svg {{ max-width: none !important; }}"
  }});
</script>
</body>
</html>
"""

TITLES = {
    "01-usecase": "系统用例图",
    "02-flow-order": "下单支付流程图",
    "03-flow-ship": "商家发货流程图",
    "04-flow-refund": "退款处理流程图",
    "05-flow-audit": "商品审核上架流程图",
    "06-er": "数据库 ER 图",
    "07-arch": "系统架构图",
    "08-order-state": "订单状态机图",
}

for key, code in DIAGRAMS.items():
    path = os.path.join(OUT, key + ".html")
    with open(path, "w", encoding="utf-8") as f:
        f.write(HTML.format(title=TITLES[key], code=code.strip()))
    print("html:", path)

with open(os.path.join(OUT, "index.json"), "w", encoding="utf-8") as f:
    json.dump(TITLES, f, ensure_ascii=False, indent=2)
