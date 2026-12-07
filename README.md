# 洛邑风物 · 洛阳特色产品交易平台

《JAVA+WEB 应用开发》课程设计Ⅲ（新乡工程学院 · 信息工程学院 · 计科 241-11）
选题一：家乡（洛阳）特色产品交易平台。技术栈 Spring Boot 3 + Vue 3 + MySQL 8，前后端分离，覆盖买家、商家、管理员三类角色，共 22 个前端页面。

## 一、快速开始

环境要求：JDK 17+（本项目用 JDK 21）、Maven 3.9、Node 20+、MySQL 8.0。

```powershell
# 1. 初始化数据库（脚本内含建库、建表与演示数据）
mysql -uroot -p123456 < sql\hometown_trade.sql

# 2. 启动后端（默认端口 8080）
cd backend
mvn -q package -DskipTests
java -jar hometown-web\target\hometown-trade.jar --spring.profiles.active=dev

# 3. 启动前端（端口 5173，代理 /api 与 /upload 到 8080）
cd ..\frontend
npm install
npm run dev
```

浏览器访问 <http://127.0.0.1:5173>。开发态可用 `dev` profile 关闭验证码；生产态默认开启图形验证码。

演示账号（密码算法 SHA-256 加盐）：

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | admin | admin123 | 平台后台 /admin |
| 买家 | buyer01 / buyer02 | 123456 | 前台购物下单 |
| 商家 | seller01 ~ seller04 | 123456 | 商家工作台 /seller |

商家账号分别对应河洛风物直营店、老城牡丹香斋、河洛农家优选、牡丹瓷·河洛工坊四家洛阳店铺。

## 二、目录结构

```
hometown-trade
├─ backend                      Maven 多模块后端
│  ├─ hometown-common           统一返回体 R、分页、异常、JWT、密码工具
│  ├─ hometown-domain           实体 / DTO / VO
│  ├─ hometown-dao              MyBatis-Plus Mapper（14 张表）
│  ├─ hometown-service          业务层（认证、商品、订单、店铺、统计等）
│  └─ hometown-web              控制器、拦截器、配置、启动类
├─ frontend                     Vite + Vue 3 单页应用
│  ├─ src/api                    接口封装（统一错误与 401 处理）
│  ├─ src/layouts               商城布局 / 后台布局
│  ├─ src/views                 22 个页面（前台 12 + 商家 4 + 管理 6）
│  └─ public/images             商品、店铺、横幅、头像图片
├─ sql/hometown_trade.sql       建库建表 + 演示数据（14 表）
├─ docs                         需求、数据库、接口、测试、部署文档与图表
├─ tools/loadtest.py            并发压测脚本
└─ smoke-test.ps1               22 项接口冒烟测试
```

## 三、功能概览

- 买家：首页聚合（分类、热销、店铺推荐）、商品搜索与多条件筛选排序、商品/店铺详情、购物车分组结算、地址管理、下单支付（按店铺自动拆单、满 99 包邮）、订单状态流转、确认收货、退款申请、评价、收藏、个人资料。
- 商家：入驻开店、商品上下架与编辑、订单处理与发货、评价回复、经营看板（成交额、今日订单、待发货）。
- 管理员：平台概览、店铺审核、商品审核（含驳回原因）、用户启停、订单管理与退款、分类体系维护。

## 四、关键设计

- 统一返回体 `R{code,message,data}` 与全局异常处理；`ResultCode` 集中管理错误码。
- JWT + 拦截器 + `@RequireRole` 注解完成认证授权，白名单仅放行商品、分类、店铺、评价、首页等只读接口。
- 下单按店铺拆分订单，扣库存、加销量、清购物车在同一事务内完成；运费规则"满 99 包邮，否则 6 元"。
- 订单状态：0 待付款 → 1 待发货 → 2 待收货 → 3 已完成，4 已取消，5 退款中 → 6 已退款。
- 密码加盐哈希存储，前端不保存明文；接口文档由 springdoc 生成（/swagger-ui.html）。

## 五、文档索引

| 文档 | 说明 |
| --- | --- |
| docs/01-需求规格说明书.md | 用户调研、角色权限、功能与非功能需求、用例与流程 |
| docs/02-数据库设计说明书.md | ER 图、14 张表设计、索引与初始化数据 |
| docs/03-技术选型报告.md | 关键技术选型对比与结论 |
| docs/04-测试与压测报告.md | 单元测试、接口测试、功能测试、缺陷与性能数据 |
| docs/05-部署运维手册.md | 本地部署、Nginx、Docker Compose 与排错 |
| docs/06-实习报告.md | 课程设计总结（含分工、问题与解决方案） |
| docs/api/hometown-trade-openapi.yaml | OpenAPI 3 接口文档（52 个路径 / 64 个操作） |
| docs/db-dictionary.md | 由 information_schema 导出的字段级数据字典 |
| docs/images/ | 17 张 1440×900 页面截图 |
| docs/diagrams/ | 用例图、4 张业务流程图、ER 图、架构图、状态机图 |

## 六、已知限制

- 支付为模拟支付，仅落支付流水，未对接真实支付渠道。
- 上传文件保存在本地 `upload` 目录，多实例部署需替换为对象存储。
- 缓存层预留 Redis 实现，当前默认走本地实现，未启用分布式缓存。
- 压测脚本为 Python 实现（本机未安装 JMeter），指标口径与 JMeter 一致，详见测试报告。