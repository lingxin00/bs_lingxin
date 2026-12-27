# lingxin-framework

技术框架模块：Sa-Token 登录拦截与多端隔离、密码加密、MyBatis-Plus 分页与时间自动填充、Redis 序列化、日志线程池。**只依赖 `lingxin-common`，不放业务代码**。

## 配置清单（包 `org.example.bs_lingxin.framework.config` 下）

| 类 | 路径 | 作用 |
|---|---|---|
| `SaTokenConfig` | `SaTokenConfig/SaTokenConfig.java` | 注册 Sa-Token 拦截器并做登录/设备校验 |
| `SaTokenExceptionHandler` | `SaTokenConfig/SaTokenExceptionHandler.java` | `NotLoginException` → `Result.fail(UNAUTHORIZED, "账号未登录或登录已过期")` |
| `PasswordBCrypt` | `PasswordBCrypt/PasswordBCrypt.java` | `BCryptPasswordEncoder` Bean；安全过滤链关闭 CSRF 并 `anyRequest().permitAll()`，鉴权全部交给 Sa-Token |
| `MybatisPlusConfig` | `MybatisPlusConfig/MybatisPlusConfig.java` | 注册 `MybatisPlusInterceptor` + `PaginationInnerInterceptor(DbType.MYSQL)`，单页上限 1000 |
| `MybatisMetaObjectHandler` | `MybatisPlusConfig/MybatisMetaObjectHandler.java` | `@TableField(fill=INSERT)` 的 `createTime`、`INSERT_UPDATE`/`UPDATE` 的 `updateTime` 自动填充 |
| `AsyncConfig` | `pool/AsyncConfig.java` | `@Bean("logExecutor")`：core=5、max=30、queue=500、keepAlive=60s、前缀 `log-thread-`、拒绝策略 `CallerRunsPolicy`、关闭时等待未完成任务（10s） |
| `RedisConfig` | `RedisTemplate/RedisConfig.java` | `RedisTemplate<String,Object>`：key/hashKey 用 `StringRedisSerializer`，value/hashValue 用带类型信息的 `GenericJacksonJsonRedisSerializer` |

## Sa-Token 规则

拦截路径 `/**`，放行：

```
/api/admin/login
/api/user/login
/api/user/register
/api/merchant/login
/upload/**
```

其余请求先 `StpUtil.checkLogin()`，再按**请求路径前缀**校验 token 的 device（`SaTokenConfig#checkDevice`）：

| 路径前缀 | 要求的 device | 例外（按自己身份） |
|---|---|---|
| `/api/admin/**` | `admin` | 无 |
| `/api/merchant/**` | `admin` | 精确匹配 `/api/merchant/info`、`/profile`、`/logout` 时要求 `merchant` |
| `/api/user/**` | `admin` | 精确匹配 `/api/user/info`、`/profile` 时要求 `user` |
| `/api/user-address/**` | `user` | 无 |

**未列出的路径**（如 `/api/role/**`、`/api/operation-log/**`、`/api/file/**`、`/api/settlement-account/**`、`/api/category/**`、`/api/product/**`、`/api/promotion/**`、`/api/cart/**`、`/api/main-order/**`、`/api/review/**`、`/api/return-order/**` 等）**只校验登录、不限制身份**，任意已登录的 user/merchant token 都可以调用对应接口，包括后台管理接口。现有做法是“黑名单式”设备校验，新增业务路径默认放行，属于需要优先修正的安全设计（建议改成按路径白名单或 `@SaCheckRole` / 自定义注解显式声明可访问身份）。

## Sa-Token 与登录态

- token 头名称 `lingxin`、有效期 30 天、`is-share=false`、`active-timeout=1800` 等配置在 `lingxin-server/src/main/resources/application.yml`。
- 各登录接口通过 `SaLoginParameter().setDeviceType(LoginDevice.ADMIN/MERCHANT/USER)` 写入 device；业务模块使用 `StpUtil.getLoginIdAsLong()` 取当前用户 id。
- 在线缓存：system 写 `admin:online:<token>`，member 写 `user:online:<token>`、`merchant:online:<token>`，值包含登录信息 JSON，TTL 取 `tokenTimeout`。退出时删除对应 key。

## 其它约定

- 密码统一 `BCryptPasswordEncoder`（`PasswordEncoder` Bean），各 Service 通过构造注入使用。
- Redis value 带 `@class` 类型信息（`enableUnsafeDefaultTyping`），能还原业务对象，但只应写入自有可信数据，不要直接把外部输入放进 Redis；另外 `RedisTemplate` 与自动配置的 `StringRedisTemplate` 并存。
- 日志线程池 Bean 名 `logExecutor`，`FileCleaner` 的 `@Async` 尚未指定该执行器（会走默认异步执行器），建议 `@Async("logExecutor")` 或单独建线程池。
- 包名大小写不规范（`SaTokenConfig`、`PasswordBCrypt` 既作包名又作类名，`RedisTemplate` 与 Spring 类同名），建议改成小写包名（如 `satoken`、`security`、`redis`、`mybatis`）。
- 待补：全局的 `HttpMessageNotReadableException` / 类型不匹配等异常处理（目前在 common 也只有通用兜底）；CORS 配置（若前后端分离部署跨域）。

## 依赖

`lingxin-common`、`sa-token-spring-boot4-starter`、`mybatis-plus-spring-boot4-starter`、`spring-boot-starter-security`、`spring-data-redis`、Lombok（optional）。
