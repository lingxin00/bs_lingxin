# bs_lingxin

食品电商后端。Maven 单体多模块工程，共 7 个模块，已在 `lingxin-server` 中聚合为一个可执行 jar。

本 README 按**当前代码**整理。各模块的接口、表结构、机制和已知问题见各模块目录下的独立 README。

## 技术栈

| 组件 | 版本 | 说明 |
|---|---|---|
| JDK | 27 | 根 pom `java.version=27`、`maven.compiler.release=27`，需安装 JDK 27 |
| Spring Boot | 4.0.9 | Spring Framework 7 / Jakarta EE 11；启动类开启 `@EnableAsync` |
| MyBatis-Plus | 3.5.18.1 | `mybatis-plus-spring-boot4-starter` + `mybatis-plus-jsqlparser`，已注册分页插件（单页上限 1000） |
| Sa-Token | 1.46.0 | `sa-token-spring-boot4-starter`，token 头名称 `lingxin`，按 `deviceType` 隔离 admin / merchant / user |
| Spring Security | 随 Boot | 只用 `BCryptPasswordEncoder`，安全过滤链被配置为放行全部请求，鉴权交给 Sa-Token |
| Jackson | 3 | `tools.jackson.databind.json.JsonMapper` 用于登录态缓存 |
| fastjson2 | 2.0.66 | 只用于操作日志入参序列化与脱敏 |
| 支付宝 SDK | 4.11.54.ALL | 沙箱支付表单 + 异步通知验签 |
| Redis | - | 登录在线缓存、分类/商品/活动缓存，Sa-Token 会话存储（取决于 Sa-Token 配置） |
| MySQL | `mysql-connector-j` | 业务数据源，库名见 `application-dev.yml` |
| RabbitMQ | `spring-boot-starter-amqp` | 已引入依赖，代码中尚未使用 |
| cpolar | 外部客户端 | 本地开发时由 `CploarConfig` 启动，用于给支付宝回调提供公网地址 |

## 模块划分

| 模块 | 职责 | 当前状态 |
|---|---|---|
| `lingxin-common` | `Result`、`ResultCode`、`BusinessException`、全局异常处理、`@OperationRecord`、分页基类、`LoginDevice`，以及（位置不太合适的）`CploarConfig` | 公共基础 |
| `lingxin-framework` | Sa-Token 拦截与设备隔离、密码加密、Spring Security 过滤链、MyBatis-Plus 分页/自动填充、Redis 序列化、日志线程池 | 技术组件装配 |
| `lingxin-module-system` | 管理员、角色、操作日志（切面）、文件上传/预览 | 全链路已实现 |
| `lingxin-module-member` | C 端用户、收货地址、商家、商家结算账户 | 全链路已实现 |
| `lingxin-module-product` | 分类、商品、商品图片、SKU、营销活动、活动-SKU 关联 | 全链路已实现（营销绑定为基础实现，缺少跨表 VO 填充与业务校验，见模块 README） |
| `lingxin-module-trade` | 购物车、主/子订单、订单明细、支付（支付宝 + cpolar）、评价、售后 | 有完整分层代码，但下单、支付回调、发货、退款等核心链路仍是半成品/存在缺陷（见模块 README） |
| `lingxin-server` | 启动类、运行时配置、依赖聚合、唯一打包出口 | 可执行模块 |

## 模块依赖

```
lingxin-server
  ├── lingxin-common
  ├── lingxin-framework ──────────────► lingxin-common
  ├── lingxin-module-system ──────────► lingxin-framework ─► lingxin-common
  ├── lingxin-module-member ──────────► lingxin-framework ─► lingxin-common
  ├── lingxin-module-product ─────────► lingxin-common
  └── lingxin-module-trade ───────────► lingxin-framework
                                      ├─► lingxin-common
                                      ├─► lingxin-module-product
                                      └─► lingxin-module-member
```

箭头方向即依赖方向。

### 依赖规则

1. **`lingxin-common` 不依赖任何模块**；`GlobalExceptionHandler` @RestControllerAdvice 也在这里。
2. **`lingxin-framework` 只依赖 `lingxin-common`**，只放技术配置，不引用业务类型（从 `LoginDevice` 取身份常量除外）。
3. **业务模块之间只有 `trade → product`、`trade → member` 两条单向依赖**；`product → trade`、`member → product/trade` 都不允许。
4. **只有 `lingxin-server` 配置了 `spring-boot-maven-plugin`**，其余模块只产出普通 jar。
5. 业务模块通过 `lingxin-framework` 使用 `StpUtil`，经 `lingxin-common` 获得 web/validation/Jackson 传递依赖。
6. 包名都必须以 `org.example.bs_lingxin` 开头，启动类默认扫描根包，不需要 `scanBasePackages`。

## 目录结构

```
bs_lingxin
├── pom.xml                       # 父 POM，统一依赖版本与编译插件
├── sql/sys_file.sql              # 文件表建表脚本（其他业务表未附 SQL）
├── lingxin-common/               # 公共基础
├── lingxin-framework/            # 技术配置
├── lingxin-module-system/        # admin / role / operationlog / aspect / file
├── lingxin-module-member/        # user / userAddress / merchant / settlementAccount
├── lingxin-module-product/       # category / product / sku / image / promotion
├── lingxin-module-trade/         # cart / order / payment / review / aftersale
└── lingxin-server/               # 启动类、application*.yml、唯一可执行 jar
```

## 快速开始

要求：JDK 27、Maven 3.9+、MySQL、Redis。RabbitMQ 目前代码未使用，可不启动。

1. 进入 `lingxin-server/src/main/resources/`：
   - 复制 `application-dev.yml.template` 为 `application-dev.yml`；
   - 填写 MySQL、Redis 连接，按需填写 RabbitMQ、支付宝沙箱、cpolar 配置。
   仓库里已有一个本地 `application-dev.yml`（不要把它和模板一起提交；见安全说明）。
2. 导入 SQL。仓库只带了 `sql/sys_file.sql`，其他表（`admin`、`role`、`operation_log`、`user`、`user_address`、`merchant`、`settlement_account`、`category`、`product`、`product_image`、`product_sku`、`promotion`、`product_promotion`、`cart`、`main_order`、`sub_order`、`order_item`、`payment`、`review`、`return_order`）需要从已有库导出或自行补建表脚本。
3. 启动：

```bash
# 编译并跳过测试
mvn clean package -DskipTests

# 运行（名称来自 lingxin-server/pom.xml 的 finalName）
java -jar lingxin-server/target/bs_lingxin.jar
```

或 IDE 中直接运行 `org.example.bs_lingxin.BsLingxinApplication`。默认端口 **8624**，激活 profile `dev`。线上使用 `--spring.profiles.active=prod`（`application-prod.yml` 已存在，凭据需自行填写）。

## 接口约定

- 统一响应：`{ "code": 200, "msg": "操作成功", "data": ... }`，HTTP 状态码恒为 200，业务结果看 `code`（成功为 200）。
- 鉴权：除登录/注册及 `/upload/**` 外，所有接口都要求登录；请求头 token 名称为 `lingxin`（见 `sa-token.token-name`）。
- 身份隔离：通过 Sa-Token 的 `deviceType` 区分 `admin` / `merchant` / `user`。`lingxin-framework` 的 `SaTokenConfig#checkDevice` 按路径前缀做隔离：
  - `/api/admin/**` 必须 `admin`；
  - `/api/merchant/**` 除 `/info`、`/profile`、`/logout` 外必须 `admin`；
  - `/api/user/**` 除 `/info`、`/profile` 外必须 `admin`；
  - `/api/user-address/**` 必须 `user`；
  - 其他路径不做设备限制（**注意：这会让不少后台管理接口默认对所有已登录身份开放，详见 `lingxin-framework/README.md`**）。
- 分页：继承 `BasePageQueryDTO`，`current` 默认 1、`size` 默认 10（1~1000）。分页接口统一返回 `PageResult`：`{ records, total, current, size, pages }`；空结果返回空 `records`，不再抛业务异常。
- 请求方式：写操作统一 `@RequestBody`（JSON），`PUT`/`DELETE` 的 id 统一用路径变量 `@PathVariable`；列表查询用 `@ModelAttribute`（query 参数）。
- 文件：`/api/file/upload` 上传到本地 `lingxin.file.dir`（默认 `./uploads/`），静态访问前缀 `/upload/**`；支持 `jpg/jpeg/png/webp/pdf`，单文件 ≤ 5MB。

## 当前已知的主要问题

第一轮文档整理发现的问题中，接口契约与分页（`PageResult`、`@RequestBody`、路径变量）、U+2011 路径、分类/商品/活动缓存写入不完整对象与分类缓存 TTL、空结果抛异常、`RoleController` 路径变量绑定、`SubOrder` 路由与物流查询、订单明细查询、文件预览条件、支付 `BeanUtils.copyProperties` 参数顺序等已在后续修复（详见各模块 README）。当前仍存在的主要问题：

| 严重度 | 问题 | 位置 |
|---|---|---|
| 高 | 设备隔离是“黑名单式”，`/api/role/**`、`/api/settlement-account/**` 等后台接口未限制 `admin` | `lingxin-framework/.../SaTokenConfig.java` |
| 高 | 购物车以外的订单/售后/评价归属校验仍不完整（主/子订单详情、子订单发货收货、售后详情/审核等） | `lingxin-module-trade/.../order/`、`aftersale/`、`review/` |
| 高 | 下单只插入主订单，未拆子单/明细、不扣库存、不清购物车；支付回调验签后没有调用 `OrderPayCallbackService.markPaid` | `lingxin-module-trade/.../order/`、`payment/` |
| 高 | `application-dev.yml` 提交了 MySQL/Redis/ RabbitMQ/ cpolar 邮箱密码、支付宝沙箱私钥等明文凭据 | `lingxin-server/src/main/resources/` |
| 中 | 支付宝支付表单请求类仍用 `AlipayTradeAdvanceConsultRequest`（咨询接口）而非 `AlipayTradePagePayRequest` | `lingxin-module-trade/.../AlipayPayService.java` |
| 中 | 多个 VO 的跨表字段未填充（商品/分类/SKU/活动/活动-SKU 绑定），营销绑定缺少 SKU 与活动归属校验 | `lingxin-module-product/` |
| 中 | 全局异常处理未单独覆盖参数类型不匹配、body 解析失败、缺参、唯一键冲突等，会落到 500 | `lingxin-common/.../GlobalExceptionHandler.java` |
| 低 | `spring-boot-starter-amqp`、`redisson` 已声明未使用；`HELP.md` 原为 Spring Initializr 模板 | 根 pom / server / 文档 |

## 各模块文档

| 模块 | 文档 |
|---|---|
| 基础公共 | [lingxin-common/README.md](lingxin-common/README.md) |
| 技术框架 | [lingxin-framework/README.md](lingxin-framework/README.md) |
| 系统管理 | [lingxin-module-system/README.md](lingxin-module-system/README.md) |
| 账号主体 | [lingxin-module-member/README.md](lingxin-module-member/README.md) |
| 商品中心 | [lingxin-module-product/README.md](lingxin-module-product/README.md) |
| 交易域 | [lingxin-module-trade/README.md](lingxin-module-trade/README.md) |
| 启动与打包 | [lingxin-server/README.md](lingxin-server/README.md) |
