# lingxin-module-system

系统管理模块：管理员、角色、操作日志（切面 + 查询）、文件上传/预览。全链路（Controller → Service → Mapper → XML）已实现。

## 目录（包 `org.example.bs_lingxin.system` 下）

| 子包 | 内容 |
|---|---|
| `admin` | 管理员登录/资料/增改查：`AdminController`、`AdminService(Impl)`、`AdminMapper` + `mapper/AdminMapper.xml`、`Admin`、`AdminLoginDTO/AdminPageQueryDTO/AdminProfileDTO/AdminQueryDTO/AdminSaveDTO`、`AdminLoginVO/AdminVO` |
| `role` | 角色：`RoleController`、`RoleService(Impl)`、`RoleMapper` + `mapper/RoleMapper.xml`、`Role`、`RolePageQueryDTO/RoleSaveDTO`、`RoleVO` |
| `operationlog` | 操作日志：`OperationLogController`、`OperationLogService(Impl)`、`OperationLogMapper` + `mapper/OperationLogMapper.xml`、`OperationLog`、`OperationLogPageQueryDTO`、`OperationLogVO` |
| `aspect` | `OperationService`：`@Aspect` 环绕 `@OperationRecord` 方法，切面采集并异步落库 |
| `file` | `FileController`、`FileService(Impl)`、`FileCleaner`、`SysFileMapper`、`SysFile`、`FileProperties`、`FileWebConfig`、`FileDeleteDTO`、`FileVO/BatchResultVO` |

## 接口

### 管理员 `/api/admin`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/login` | `@Valid @RequestBody AdminLoginDTO`；BCrypt 校验；`StpUtil.login(id, device=admin)`；返回含 token 的 `AdminLoginVO`；写 Redis `admin:online:<token>` |
| POST | `/logout` | 删除在线缓存并 `StpUtil.logout()` |
| GET | `/info` | 当前管理员（id 取自 token），返回 `AdminVO`（带角色名，不含密码） |
| PUT | `/profile` | 修改自己：`realName / phone / email / avatar / password`（密码为空不修改） |
| PUT | `/{id:\d+}` | 修改其他管理员（`AdminSaveDTO`：username/realName/phone/email/avatar/status/roleId/password；改 username 时先查重） |
| DELETE | `/profile` | 逻辑注销自己并登出 |
| GET | `/page` | 手写分页（`current`≤50），返回 `{records,total,pages,current,size}` |
| GET | `/getOne` | 多条件查询单个管理员（`AdminQueryDTO`） |
| POST | `/add` | 新增管理员（`AdminSaveDTO`，密码 BCrypt 加密） |

除 `login` 外均带 `@OperationRecord`。登录未校验 `status` 封禁、未记录 `lastLoginTime/lastLoginIp`。`AdminServiceImpl.removeLogicById` 抛裸 `RuntimeException`。`/page` 返回 `PageResult<AdminVO>`；`/getOne` 仍直接返回 `Admin` 实体（含密码哈希字段）。

### 角色 `/api/role`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/page` | 手写分页（`current`≤50），返回 `PageResult<Role>`（`{records,total,current,size,pages}`，空页返回空 `records`） |
| GET | `/{id}` | 查询角色（`@PathVariable Long id`） |
| GET | `/getOne` | 多条件查询单个角色 |
| POST | `/add` | 新增（`@Valid @RequestBody RoleSaveDTO`） |
| PUT | `/{id}` | 修改（`@PathVariable Long id` + `@Valid @RequestBody RoleSaveDTO`，路径 id 优先） |
| DELETE | `/{id}` | 逻辑删除（`@PathVariable Long id`） |

角色接口均无 `@OperationRecord`，无角色-权限表。

### 操作日志 `/api/operation-log`

- `GET /page`：`@Valid @ModelAttribute OperationLogPageQueryDTO` 分页查询（MP 分页），返回 `PageResult<OperationLog>`（`{records,total,current,size,pages}`，空页返回空 `records`），映射 XML `mapper/OperationLogMapper.xml`。
- 写入由 `aspect/OperationService` 完成：
  - 切 `@OperationRecord` 方法，`finally` 中组装日志，业务异常不影响日志、日志失败不影响业务；
  - 采集 module/type/desc、URL、HTTP 方法、IP（`X-Forwarded-For` → `X-Real-IP` → `Proxy-Client-IP` → remoteAddr，IPv6 回环转 127.0.0.1）、User-Agent、入参 JSON；
  - 入参用 fastjson2 序列化，`password/passwd/pwd/oldPassword/newPassword/confirmPassword/token/accessToken/refreshToken/secret/idCard/bankCard` 值替换为 `***`，超过 1000 字符截断；跳过 ServletRequest/ServletResponse/MultipartFile；
  - `adminId` 仅在登录设备为 `admin` 时写入，商家/用户 id 记为 null；
  - 调用 `OperationLogService.saveAsync` 异步落库（`@Async`，未指定 executor）。

### 文件 `/api/file`

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| POST | `/upload` | `file`（必填）、`bizType`（默认 common）、`bizId` | 单文件上传，返回 `FileVO` |
| POST | `/upload/batch` | `files`、`bizType`、`bizId` | 批量上传，返回 `BatchResultVO<FileVO>`（成功列表 + 失败下标/文件名/原因） |
| DELETE | `/{id}` | path id | 逻辑删除（status 置 0）并异步删物理文件 |
| DELETE | `/batch` | `@Valid @RequestBody FileDeleteDTO{ids}` | 批量删除，返回 `BatchResultVO<Long>` |
| GET | `/preview/{id}` | path id | 流式预览/下载文件（Content-Disposition: inline） |

规则：

- 扩展名白名单 `jpg/jpeg/png/webp/pdf`，单文件 ≤ 5MB；
- 存储路径 `lingxin.file.dir`（默认 `./uploads/`，启动时 `FileProperties.@PostConstruct` 创建并规范化为绝对路径），文件名 `yyyy/MM/dd/<32位UUID>.<ext>`，URL = `lingxin.file.url-prefix`（默认 `/upload`）+ objectKey；
- `FileWebConfig` 把 `/upload/**` 映射到本地目录，静态访问不走登录鉴权；`SaTokenConfig` 已放行 `/upload/**`；
- 记录上传者 `ownerType`（device）+ `ownerId`；删除/预览时 `checkOwner`：admin 可操作任意文件，其他身份只能操作自己上传的；批量删除只捕获 `BusinessException`；
- 表 `sys_file`，建表脚本 `sql/sys_file.sql`；实体 `SysFile` 放在拼写错误的包 `file.enity`（不影响运行，但 `type-aliases-package: org.example.bs_lingxin.**.entity` 扫不到它）；上传接口无 `@OperationRecord`。

**已知问题**：`FileServiceImpl.preview` 条件写反 —— `if (file == null || file.getStatus() == 1) throw FILE_NOT_FOUND;`，status=1（正常）的文件无法预览，status=0（已删除）反而能预览，应改为 `!= 1`。

## 依赖

`lingxin-common`、`lingxin-framework`、`mybatis-plus-spring-boot4-starter`、`spring-boot-starter-aop`、`spring-boot-starter-web`、`fastjson2`（操作日志序列化/脱敏）、`spring-data-redis`（管理员在线缓存）、Lombok（optional）。
