# lingxin-common

公共基础模块：统一响应、错误码、业务异常、全局异常处理、操作日志注解、分页基类与统一分页结果、登录端常量，以及一个位置不太合适的 cpolar 自动启动配置。**不依赖任何业务模块**。

## 内容清单

| 类型 | 路径（包 `org.example.bs_lingxin.common` 下） | 说明 |
|---|---|---|
| 响应体 | `Result.java` | `Result<T>`，字段 `code / msg / data` |
| 错误码 | `enums/ResultCode.java` | 枚举，含 `code` 与 `message`；成功为 `SUCCESS(200, "操作成功")`，兜底 `UNKNOWN(999)` |
| 业务异常 | `exception/BusinessException.java` | 携带 `Integer code`；构造器：`(String,Integer)`、`(String)`（code 默认 500）、`(ResultCode)`、`(ResultCode,String)` |
| 全局异常处理 | `exception/GlobalExceptionHandler.java` | `@RestControllerAdvice`，见下 |
| 操作日志注解 | `annotation/OperationRecord.java` | 方法级，`module() / type() / desc()` 三个属性，默认空串 |
| 分页基类 | `dto/BasePageQueryDTO.java` | `current`（Long，默认 1，`@Min(1) @NotNull`）、`size`（Long，默认 10，`@Min(1) @Max(1000) @NotNull`）；业务分页 DTO 继承它 |
| 分页结果 | `PageResult.java` | 统一分页返回 `PageResult<T>`，字段 `records / total / current / size / pages`；`records` 永不为 null；提供 `of(records,total,current,size)`、`empty(current,size)`、`map(Function)`（转换 VO 时保留分页信息） |
| 登录端常量 | `constant/LoginDevice.java` | `ADMIN="admin"`、`MERCHANT="merchant"`、`USER="user"`，与 Sa-Token `device` 对应 |
| cpolar 配置 | `cploar/CploarConfig.java` | 见下 |

### Result

- `Result.success()` / `Result.success(data)`：code=200、msg=`操作成功`。
- `Result.fail()`：`UNKNOWN`；`fail(ResultCode)`；`fail(ResultCode, msg)`（覆盖提示）；`fail(Integer code, String msg)`。
- 业务层一般直接抛 `BusinessException`，由全局异常处理器转成 `Result.fail`。

### PageResult

- 所有分页接口统一返回 `PageResult<T>`：`{ "records": [...], "total": 0, "current": 1, "size": 10, "pages": 0 }`。
- 空结果返回空 `records`（`total=0`），不再抛 `DATA_EMPTY` / `DATA_QUERY_FAILED` 之类的业务异常；`pages` 由 `total` 与 `size` 向上取整计算，`size<=0` 时为 0。

### GlobalExceptionHandler

| 捕获 | 返回 |
|---|---|
| `BusinessException` | `Result.fail(e.getCode(), e.getMessage())`，error 日志 |
| `MethodArgumentNotValidException` | `BAD_REQUEST` + 第一个字段错误的 `defaultMessage`，warn 日志 |
| `Exception` | `INTERNAL_SERVER_ERROR`，提示“服务器内部错误，请稍后重试”，error 日志带堆栈 |

注意：未单独处理 `MethodArgumentTypeMismatchException`、`HttpMessageNotReadableException`、`MissingServletRequestParameterException`、`DuplicateKeyException` 等；Sa-Token 的未登录异常由 `lingxin-framework` 的 `SaTokenExceptionHandler` 单独处理。`@Valid` 用在 `@RequestParam` 简单类型或 `@PathVariable` 上不会触发校验。

### ResultCode

覆盖通用（成功/请求错误/未登录/无权限/未找到/服务器错误/未知）、分页（页码/页大小/页码过大）、账号（登录失败、禁用、已存在等）、业务数据（空、写失败）、商品/活动/订单/售后/评价/文件（空文件、类型不支持、过大、不存在、丢失、上传/预览失败、路径非法、无权限）等场景。需要新增错误时在此枚举追加，避免散落魔法数字。

### CploarConfig（建议迁移）

- `@Component @Order(1)`，`@ConditionalOnBooleanProperty(prefix="cpolar", name="auto-start")`：只有 `cpolar.auto-start=true` 时才装配。
- 读取 `cpolar.exe-path`、`cpolar.local-port`（字段默认 8080，模板配 8624）。
- 启动时请求 `http://127.0.0.1:4040/api/tunnels` 检查是否已有隧道；没有则执行 `ProcessBuilder(exePath, "http", port)` 启动 cpolar，开线程读取其输出到日志，最多 20 秒轮询公网地址；应用关闭时 `@PreDestroy` 销毁子进程。
- 问题：这是第三方工具进程管理，放在“纯公共”模块里混入了 Spring 运行期逻辑；并且这里查的是 cpolar 本地 API 端口 `4040`，而 `lingxin-module-trade` 的 `CpolarTunnelService` 默认配置端口是 `9200`（`cpolar.web-ui`），两处端口默认值不一致，需统一。

## 依赖与边界

依赖：Spring Boot Web MVC、Validation、Lombok（optional）。`Result`/`PageResult`/`ResultCode`/`BusinessException` 是其它模块的基础，修改签名要全仓库重新编译。建议保持 common 不引入 Spring 运行组件；`CploarConfig` 更适合放到 `lingxin-server` 或 trade 的 cpolar 集成包中。
