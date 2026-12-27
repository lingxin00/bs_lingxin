# lingxin-server

启动与配置模块：唯一可执行出口，负责依赖聚合、`spring-boot-maven-plugin` 打包和运行时配置。

## 启动

- 启动类：`org.example.bs_lingxin.BsLingxinApplication`，`@SpringBootApplication` + `@EnableAsync`。
- 构建：

```bash
mvn clean package -DskipTests
java -jar lingxin-server/target/bs_lingxin.jar
```

产物名由本模块 `finalName`（`bs_lingxin`）决定。IDE 直接运行启动类亦可。默认激活 `dev`，端口 **8624**。

## 配置文件

`src/main/resources/`：

| 文件 | 说明 |
|---|---|
| `application.yml` | 公共配置：应用名 `bs_lingxin`、激活 profile `dev`；multipart 单文件 5MB / 单请求 20MB；`lingxin.file.dir=./uploads/`、`lingxin.file.url-prefix=/upload`；MyBatis-Plus（`mapper-locations: classpath*:mapper/**/*.xml`，`type-aliases-package: org.example.bs_lingxin.**.entity`，`id-type: auto`，逻辑删除字段 `isDeleted`，删=1/未删=0）；Sa-Token（`token-name: lingxin`、`token-style: simple-uuid`、`timeout: 2592000` 秒即 30 天、`is-concurrent: true`、`is-share: false`、`active-timeout: 1800` 秒） |
| `application-dev.yml.template` | 开发环境模板，使用前复制为 `application-dev.yml` 并填写数据库/Redis/支付宝/cpolar 等 |
| `application-dev.yml` | 本地开发配置；**当前仓库中该文件包含明文凭据**（MySQL、Redis、RabbitMQ guest/guest、cpolar 邮箱密码、支付宝沙箱私钥等），不应提交到版本库，应改用环境变量或移出仓库 |
| `application-prod.yml` | 生产 profile 配置，凭据需自行填写；通过 `--spring.profiles.active=prod` 启用 |
| `application.properties` | 空文件（仅占位，可删除） |

`application-dev.yml.template` 涉及的配置项：

- `server.port: 8624`；日志：root info、`org.example.bs_lingxin.mapper: debug`、`org.springframework: warn`，输出文件 `lingxin.log`（单文件 10MB、保留 30 天、总上限 1GB）。
- `spring.datasource`（MySQL，库 `food_market`，`serverTimezone=Asia/Shanghai`）；`spring.data.redis`（127.0.0.1:6379，database 0）；`spring.rabbitmq`（guest/guest，当前代码未使用，可不配）。
- `cpolar`：`auto-start`、`exe-path`、`local-port: 8624`、`web-ui: http://127.0.0.1:9200/api/v1`、`email`、`password`、`tunnel-name`。
- `alipay`：`app-id`、`private-key`、`public-key`、`gateway-url`、`public-base-url`（注释说明仅作兜底）。

## 依赖聚合

`lingxin-server` 依赖：`lingxin-common`、`lingxin-framework`、`lingxin-module-system`、`lingxin-module-member`、`lingxin-module-product`、`lingxin-module-trade`，以及 `spring-boot-starter-web`、`spring-boot-starter-test`、`spring-boot-starter-amqp`（未使用）、`mysql-connector-j`（运行时）、Lombok（optional）。新增业务模块时需在此追加依赖，否则不会进入可执行 jar。

## 测试

仅一个 `src/test/java/org/example/bs_lingxin/BsLingxinApplicationTests.java` 的 `contextLoads()`，启动 Spring 上下文需要可用的 MySQL/Redis 配置；尚未有单元测试或集成测试。

## 已知问题 / 注意

1. `application-dev.yml` 含明文密钥，立即从版本库移除并轮换已泄露凭据；模板文件也不应写入真实值。
2. cpolar 本地 API 端口不一致：`CploarConfig` 读取 `http://127.0.0.1:4040/api/tunnels`，而 `CpolarTunnelService` 默认 `cpolar.web-ui` 为 `9200`；模板里也是 9200。需确认实际 cpolar 版本端口并统一。
3. `type-aliases-package: org.example.bs_lingxin.**.entity` 覆盖不到 `system.file.enity`（包名拼写错误），若有依赖别名的 XML 需留意。
4. `application.properties` 为空文件，可删除；`spring-boot-starter-amqp` 未使用，若短期不上消息队列可移除依赖以精简启动。
5. 其他模块 README 中列出的业务缺陷（营销 Bean 缺失、文件预览条件反了、下单/回调未完成等）会影响服务可用性，启动前需先修。
6. 除 `sql/sys_file.sql` 外没有其它表结构的 SQL 脚本，部署时需要外部提供。
