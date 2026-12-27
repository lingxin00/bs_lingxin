# lingxin-module-member

账号主体模块：C 端用户、收货地址、商家、商家结算账户。全链路（Controller → Service → Mapper → XML）已实现。

## 目录（包 `org.example.bs_lingxin.member` 下）

| 子包 | 内容 |
|---|---|
| `user` | `UserController("/api/user")`、`UserServiceImpl`、`UserMapper` + `UserMapper.xml`、实体 `User`，DTO：`UserLoginDTO/UserRegisterDTO/UserPageQueryDTO/UserProfileDTO/UserStatusDTO/UserUpdateDTO`，VO：`UserLoginVO/UserVO` |
| `userAddress` | `UserAddressController("/api/user-address")`、`UserAddressServiceImpl`、`UserAddressMapper`、`UserAddress`、`UserAddressSaveDTO/UserAddressVO` |
| `merchant` | `MerchantController("/api/merchant")`、`MerchantServiceImpl`、`MerchantMapper` + `MerchantMapper.xml`、`Merchant`，DTO：`MerchantLoginDTO/MerchantPageQueryDTO/MerchantProfileDTO/MerchantSaveDTO`，VO：`MerchantLoginVO/MerchantVO` |
| `settlementAccount` | `SettlementAccountController("/api/settlement-account")`、`SettlementAccountServiceImpl`、`SettlementAccountMapper` + `SettlementAccountMapper.xml`、`SettlementAccount`、`SettlementAccountPageQueryDTO/SettlementAccountSaveDTO/SettlementAccountVO` |

三套账号共用 Sa-Token，通过 device 区分：管理员 `admin`、商家 `merchant`、用户 `user`（常量在 `lingxin-common` 的 `LoginDevice`）。密码统一 BCrypt。

## 用户 `/api/user`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/login` | `@Valid @RequestBody UserLoginDTO{phone,password}`；按手机号查；`status==0` 抛 `ACCOUNT_DISABLED`；成功后更新 `lastLoginTime/lastLoginIp`（IP 由 `X-Forwarded-For` 第一段→`X-Real-IP`→remoteAddr 解析，截断 50），`StpUtil.login(userId, device=user)`，写 Redis `user:online:<token>`，返回 `UserLoginVO`（含 token） |
| POST | `/register` | `@Valid @RequestBody UserRegisterDTO{username,phone,password,nickname}`；username/phone 查重；昵称空用 username；默认 status=1、isDeleted=0 |
| GET | `/page` | `@Valid @ModelAttribute UserPageQueryDTO{phone,status}` + 分页参数；MP 分页，`current>50` 抛 `PAGE_TOO_LARGE`，返回 `PageResult<UserVO>`（含 total/pages，空页 records 为空） |
| GET | `/info` | 当前用户 `UserVO`（id 取自 token） |
| GET | `/{id:\d+}` | 按 id 查 `UserVO` |
| PUT | `/status/{id:\d+}` | 改状态（仅 0/1） |
| PUT | `/{id:\d+}` | 管理员改用户（`UserUpdateDTO`：username/phone/email/avatar/nickname/status/password；查重 username/phone/email；密码有值才加密；密码为空保留原值） |
| PUT | `/profile` | 当前用户改 `nickname/avatar/email`（email 唯一校验） |
| DELETE | `/{id:\d+}` | 逻辑删除 |

用户接口无 `@OperationRecord`。`UserMapper` 有 `selectUserPageOffset/selectUserCount` XML，但 Service 实际走 MP 分页；查重 SQL 为原生 `@Select`，不带 `is_deleted` 过滤（逻辑删行仍占唯一值）。

## 收货地址 `/api/user-address`

仅 `device=user` 可访问。所有操作以 `StpUtil.getLoginIdAsLong()` 为 userId，不信任前端传入。

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/list` | 当前用户地址列表，按 `isDefault desc, id desc` |
| GET | `/default` | 默认地址（`isDefault=1` 最新一条；无则 `DEFAULT_ADDRESS_NOT_FOUND`） |
| GET | `/{id}` | 详情；非本人或不存在统一 `ADDRESS_NOT_FOUND` |
| POST | `/add` | `@RequestBody UserAddressSaveDTO`；忽略传入 id；该用户第一条地址强制设为默认；设默认前清空其它默认 |
| PUT | `/{id}` | 修改（路径 id 优先）；userId 只认 token；isDefault 为 null 时按 0 |
| DELETE | `/{id}` | 物理删除（表无 `@TableLogic`）；删除的是默认地址时，把该用户最新一条设为默认 |

`UserAddressSaveDTO`：`receiverName @NotBlank / receiverPhone @NotBlank / province / city / district / detail @NotBlank / postalCode / isDefault`。

## 商家 `/api/merchant`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/login` | `@Valid @RequestBody MerchantLoginDTO`；username+BCrypt 校验（**未检查 status 封禁**）；`StpUtil.login(id, device=merchant)`；写 Redis `merchant:online:<token>`；返回 `MerchantLoginVO`（含 token） |
| POST | `/logout` | 删缓存 + 登出 |
| GET | `/info` | 当前商家 `MerchantVO`（不含 password） |
| PUT | `/profile` | `@Valid @RequestBody MerchantProfileDTO`（merchantName/merchantCode/contact*/address/logo/description/password；密码留空不修改） |
| DELETE | `/profile` | 当前商家注销（逻辑删） |
| GET | `/page` | `@Valid @ModelAttribute MerchantPageQueryDTO`；XML offset 分页（`current`≤50），返回 `PageResult<MerchantVO>`（含 total，列清单不含 password，空页 records 为空） |
| GET | `/getByUsername` | 按 username 查询（`MerchantPageQueryDTO`） |
| POST | `/add` | `@Valid @RequestBody MerchantSaveDTO`；密码必填；username 查重（`countUsernameExcludeId`，包含已逻辑删除行） |
| GET | `/{id:\d+}` | 按 id 查（`MerchantVO`） |
| PUT | `/{id:\d+}` | 管理员改商家（`MerchantSaveDTO`；可改 username/merchantName/merchantCode/contact*/address/logo/description/status/password） |
| DELETE | `/{id:\d+}` | 逻辑删除 |

`MerchantMapper.xml`：列片段刻意排除 password；条件 `is_deleted=0`，支持 merchantName 模糊、其余等值、createTime 区间，`ORDER BY id ASC LIMIT offset, size`。无 `@OperationRecord`。`MerchantServiceImpl` 中有拼写 `delect()`。

## 结算账户 `/api/settlement-account`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/list` | `@Valid @ModelAttribute SettlementAccountPageQueryDTO{merchantId}` + 分页；XML offset 分页（`current`≤50），返回 `PageResult<SettlementAccountVO>`（含 total；LEFT JOIN merchant，带 merchantName，空页 records 为空） |
| GET | `/getByMerchantId` | `?merchantId=` 查列表 |
| GET | `/{id}` | 详情 |
| POST | `/add` | `@Valid @RequestBody SettlementAccountSaveDTO`；校验商家存在；accountType=1（银行卡）时 bankName 必填；isDefault=1 时先清空同商家其它默认；status 默认 1、isDefault 默认 0 |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody SettlementAccountSaveDTO`；同上校验；路径 id 优先 |
| DELETE | `/{id}` | 物理删除（表无 `@TableLogic`） |

**越权风险**：`/api/settlement-account/**` 不在 `SaTokenConfig` 的 device 限制前缀内，任意已登录身份（用户/商家/管理员）都能调用；Service 也未从登录态限制目标商家。建议加身份与商家归属校验。

## 表与字段要点

- `user`：id、username、password、phone、email、avatar、nickname、status、isDeleted(`@TableLogic`)、lastLoginTime、lastLoginIp、createTime、updateTime。
- `user_address`：id、userId、receiverName、receiverPhone、province、city、district、detail、postalCode、isDefault、createTime、updateTime。
- `merchant`：id、username、password、merchantName、merchantCode、contactName、contactPhone、contactEmail、address、logo、description、status、isDeleted、createTime、updateTime。
- `settlement_account`：id、merchantId、accountName、accountNumber、bankName、accountType（1 银行卡 2 支付宝 3 微信）、isDefault、status、createTime、updateTime。

仓库未附这些表的建表 SQL，需从已有库导出。

## 依赖

`lingxin-common`、`lingxin-framework`、`mybatis-plus-spring-boot4-starter`、`spring-data-redis`、Lombok（optional）。BCrypt 使用 `PasswordEncoder`（来自 framework）。
