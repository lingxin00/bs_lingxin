# lingxin-module-trade

交易域模块：购物车、主/子订单、订单明细、支付（支付宝沙箱 + cpolar 公网回调）、评价、售后（退货退款）。分层代码（Controller/Service/Mapper）齐全；本轮已统一接口契约与分页并修复部分缺陷，但下单、支付回调、发货、退款等核心链路仍不完整，使用前需先按“已知问题”处理。

## 目录（包 `org.example.bs_lingxin.trade` 下）

| 子包 | 内容 |
|---|---|
| `cart` | `CartController("/api/cart")`、`CartServiceImpl`、`CartMapper`、`Cart`、`CartAddDTO/CartUpdateDTO/CartVO` |
| `order` | 主订单 `MainOrderController("/api/main-order")`、`MainOrderServiceImpl`、`MainOrderMapper`、`MainOrder`、`OrderCreateDTO/OrderPageQueryDTO/MainOrderVO`；子订单 `SubOrderController("/api/sub-order")`、`SubOrderServiceImpl`、`SubOrderMapper`、`SubOrder`、`SubOrderShipDTO/SubOrderVO`；明细 `OrderItemController("/api/order-item")`、`OrderItemServiceimpl`、`OrderItemMapper`、`OrderItem`、`OrderItemVO` |
| `payment` | `PaymentController("/api/payment")`、`PaymentServiceImpl`、`PaymentMappeer`、`Payment`、`PaymentCreateDTO/PaymentPageQueryDTO/PaymentRefundDTO/PaymentCreateVO/PaymentVO`；`AlipayPayController("/api/alipay")`、`AlipayPayService`、`AlipayPayConfig`、`AlipayNotifyController`、`CpolarTunnelService`、`OrderPayCallbackService` |
| `review` | `ReviewController("/api/review")`、`ReviewServiceImpl`、`ReviewMapper`、`Review`、`ReviewCreateDTO/ReviewAddReplyDTO/ReviewPageQueryDTO/ReviewStatusDTO/ReviewVO` |
| `aftersale` | `ReturnOrderController("/api/return-order")`、`ReturnOrderServiceImpl`、`ReturnOrderMapper`、`ReturnOrder`、`ReturnOrderCreateDTO/ReturnOrderAuditDTO/ReturnOrderPageQueryDTO/ReturnOrderVO` |

> 约定：路径统一使用 ASCII `-`（此前 U+2011 非 ASCII 连字符已修复）；`SubOrderController` 路径已修正为 `/{id}/receive`；写操作统一 `@Valid @RequestBody`，`PUT`/`DELETE` 的 id 使用 `@PathVariable`，列表/分页查询使用 `@Valid @ModelAttribute`；分页统一返回 `PageResult`（`{records,total,current,size,pages}`，空页为空 `records`），当前页上限 50（`current>50` 抛 `PAGE_TOO_LARGE`）。

## 接口

### 购物车 `/api/cart`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/list` | 当前用户购物车（userId 强制取自 token，空车返回空列表） |
| POST | `/add` | `@Valid @RequestBody CartAddDTO{skuId @NotNull, quantity @NotNull @Min(1), selected}`；userId 强制取自 token |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody CartUpdateDTO{quantity @Min(1), selected}`；校验购物车项属于当前用户，否则 `CART_ITEM_NOT_FOUND` |
| PUT | `/checkAll` | `@RequestParam Integer selected`；只更新当前用户购物车项 |
| DELETE | `/{id}` | `@PathVariable Long id`；校验归属后物理删除 |
| DELETE | `/clearSelected` | 删除当前用户 `selected=1` 的项 |

### 主订单 `/api/main-order`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/create` | `@Valid @RequestBody OrderCreateDTO{addressId @NotNull, cartItemIds @NotEmpty, remark}`；userId 取自 token；**仍只插入 `main_order`**（未生成订单号/金额、未校验地址、未拆子单/明细、未扣库存、未清购物车） |
| GET | `/my-page` | `@Valid @ModelAttribute OrderPageQueryDTO`；userId 强制 token，条件 id/orderNo/orderStatus/payStatus/createTime，倒序；返回 `PageResult<MainOrderVO>`（`amount` 条件未参与查询） |
| GET | `/{id}` | `@PathVariable Long id`；查主订单（**无 userId 归属校验**），查不到 `DATA_QUERY_FAILED` |
| POST | `/{id}/cancel` | `@PathVariable Long id`；直接逻辑删除（`deleteOrder`），**无状态校验/库存回滚** |

`MainOrder`：`orderNo/userId/addressSnapshot(Map, JacksonTypeHandler)/totalAmount/payAmount/orderStatus(0待支付1已支付2已发货3完成4取消5售后)/payStatus(0未付1已付2已退款)/paymentId/payTime/cancelTime/finishTime/remark/isDeleted`。

### 子订单 `/api/sub-order`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/{id}/ship` | `@PathVariable Long id` + `@Valid @RequestBody SubOrderShipDTO{logisticsNo @NotBlank, logisticsCompany @NotBlank}`；`addSub` 仍执行 `insert`（已有子单会主键冲突），未记录发货时间/发货状态 |
| POST | `/{id}/receive` | `@PathVariable Long id`；`selectIdUser` 按 id 置 `shippingStatus=2`（已签收），**无归属/状态校验、无收货时间** |
| GET | `/{id}/logistics` | `@PathVariable Long id`；返回 `SubOrderVO`/物流信息，查不到 `DATA_QUERY_FAILED` |

`SubOrder`：`subOrderNo/mainOrderId/merchantId/totalAmount/shippingStatus(0待发货1已发货2已签收)/logisticsNo/logisticsCompany/shipTime/receiveTime/isDeleted`。

### 订单明细 `/api/order-item`

- `GET /{id}`：`@PathVariable Long id` → `OrderItemVO`；`OrderItemServiceimpl.selectId` 已改为返回查询结果（查不到抛 `DATA_QUERY_FAILED`）。

### 支付 `/api/payment`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/create` | `@Valid @RequestBody PaymentCreateDTO`；`addPayment` 已修正拷贝方向（DTO→Payment），但未设置 `userId`、`paymentNo`、`payStatus` 等默认值 |
| GET | `/page` | `@Valid @ModelAttribute PaymentPageQueryDTO{id,paymentNo,orderNo,userId,payStatus,payMethod}`；userId 强制 token，返回 `PageResult<PaymentVO>`，空页空 `records` |
| GET | `/{paymentNo}` | `@PathVariable String paymentNo`；按当前用户查支付单，返回 `List<PaymentVO>`（无匹配返回空列表） |
| PUT | `/update` | `@Valid @RequestBody PaymentCreateDTO`；**实现未修**：wrapper 把 `orderNo/reason/totalAmount/payMethod` 映射到 `paymentNo/payStatus` 等字段，且 `paymentMappeer.update(wrapper)` 无实体/无 set，逻辑不通；仍依赖登录态 |

`Payment`：`paymentNo/orderNo/userId/payAmount/payMethod/payStatus(0待付1成功2失败3已退款)/thirdPartyOrder/callbackData(Map, JacksonTypeHandler)/payTime/isDeleted`。`PaymentCreateDTO` 字段：`orderNo @NotBlank, tradeNO @NotBlank, payMethod @NotBlank, TotalAmount @NotNull @DecimalMin(0.01), reason @NotBlank`（`TotalAmount` 首字母大写，Jackson 绑定名字需注意）。`PaymentRefundDTO` 未被使用。

### 支付宝

- `AlipayPayConfig`：`@Bean AlipayClient`，`DefaultAlipayClient(gatewayUrl, appId, privateKey, "json", "UTF-8", publicKey, "RSA2")`，配置键 `alipay.app-id/private-key/public-key/gateway-url`。
- `POST /api/alipay/pay`：`@RequestBody PaymentCreateDTO` → `AlipayPayService.bulidPagePayForm(orderNo, String.valueOf(TotalAmount), reason)`，`text/html` 输出。**仍使用 `AlipayTradeAdvanceConsultRequest` + `AlipayTradePayModel`（预授权咨询接口），不是 `AlipayTradePagePayRequest`（电脑网站支付）**，返回内容不是可用的收银台表单；`notifyUrl` 与 `returnUrl` 都指向 `/api/alipay/notify`（POST-only），`GET /api/alipay/return` 的页面未被使用；回跳 base 取 `CpolarTunnelService.getPublicBaseUrl()`，为空时兜底 `alipay.gateway-url`（网关地址不是本服务地址）。
- `POST /api/alipay/notify`：`@RequestParam Map<String,String>`；`AlipaySignature.rsaCheckV1(params, publicKey, "UTF-8", "RSA2")` 验签、校验 `app_id`、只处理 `TRADE_SUCCESS/TRADE_FINISHED`；**验签通过后仍未调用 `OrderPayCallbackService.markPaid`**，只记日志并返回 `success`，支付成功不会改任何订单/支付状态。
- `CpolarTunnelService`：`@Component`，配置 `cpolar.web-ui`（默认 `http://127.0.0.1:9200/api/v1`）、`email/password/tunnel-name`；`RestClient` 登录取 token、查 `/tunnels` 找匹配隧道且 `public_url` 以 `https://` 开头的地址，结果缓存 60 秒；异常仅 warn 后返回 null。
- `OrderPayCallbackService.markPaid(outTradeNo, tradeNo, amount)`：构造 `OrderPageQueryDTO` 调 `mainOrderService.selectPageOrder`（内部依赖 `StpUtil` 登录态且按 userId 过滤，**支付回调无登录态会抛异常**）；金额校验形同虚设（`OrderPageQueryDTO.amount` 未参与查询）；随后调 `mainOrderService.updateOrder`（`update(wrapper)` 无 set）和 `paymentService.updatePayment`（同样依赖登录态且实现有误）。

### 评价 `/api/review`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/create` | `@Valid @RequestBody ReviewCreateDTO{orderItemId @NotNull, rating @NotNull, content, images, isAnonymous}`；userId 取 token；查 orderItem 不存在抛 `ORDER_ITEM_NOT_FOUND`；类型=1（初评）、status=1；**不校验 orderItem 是否属于当前用户/订单是否完成**；rating 未限制 1~5 |
| POST | `/add-reply` | `@Valid @RequestBody ReviewAddReplyDTO{parentReviewId @NotNull, content, images}`；查父评价不存在或非初评抛 `PARENT_REVIEW_NOT_FOUND`；以当前用户为作者、`reviewType=2`（追评），不校验是否本人 |
| GET | `/list` | `@Valid @ModelAttribute ReviewPageQueryDTO`；MP 分页；未传 parentReviewId 默认 `isNull parentReviewId`（只查初评）；未传 status 默认=1；倒序；返回 `PageResult<ReviewVO>`，空页空 `records` |
| GET | `/{id}` | 详情，返回 `ReviewVO` |
| PUT | `/{id}/status` | `@PathVariable Long id` + `@Valid @RequestBody ReviewStatusDTO{status @NotNull}`，直接 update，无状态值校验 |
| DELETE | `/{id}` | 逻辑删除 |

### 售后 `/api/return-order`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/create` | `@Valid @RequestBody ReturnOrderCreateDTO{orderItemId @NotNull, returnType @NotNull, reason, description, images, returnAmount}`；直接 DTO→实体 insert，**未设置 userId/状态/单号**，不校验订单明细 |
| GET | `/my-page` | `@Valid @ModelAttribute ReturnOrderPageQueryDTO`；userId 强制 token，返回 `PageResult<ReturnOrderVO>`，空页空 `records` |
| GET | `/{id}` | 详情，返回 `ReturnOrderVO`（无归属校验，查不到 `DATA_QUERY_FAILED`） |
| POST | `/{id}/audit` | `@PathVariable Long id` + `@Valid @RequestBody ReturnOrderAuditDTO{status @NotNull, auditRemark}`；直接把 status/auditRemark 写回，无状态机/审核人/审核时间 |
| GET | `/page` | `@Valid @ModelAttribute ReturnOrderPageQueryDTO`；全量分页（无管理员身份校验），返回 `PageResult<ReturnOrderVO>` |
| POST | `/{id}/receive-goods` | `@PathVariable Long id`；商家收货：校验存在、`returnType==2`（退货退款）、`status==1`、未收货，然后置 `receiveGoodsTime/refundTime=now`、`status=2`，无真实退款联动 |

`ReturnOrder`：`returnNo/orderItemId/userId/returnType(1仅退款2退货退款)/reason/description/images(List, JacksonTypeHandler)/returnAmount/status(0待审核1通过2已退款3已拒绝4已关闭)/auditRemark/auditorId/auditTime/refundTime/receiveGoodsTime/isDeleted`。

## 已知问题汇总（按严重度）

1. **下单链路不完整**：`createOrder` 仍只插入主订单（userId + DTO 拷贝），未生成订单号、未校验/快照地址（`addressId` 无用）、未读 SKU/库存/价格、未拆 `sub_order`/`order_item`、未扣库存、未清购物车、未计算金额；`SubOrder`/`OrderItem` 没有任何创建逻辑。
2. **支付回调不通**：`AlipayNotifyController` 验签后不调用 `OrderPayCallbackService.markPaid`；`markPaid` 依赖 `StpUtil`（无登录态会抛异常）；`MainOrderServiceImpl.updateOrder` 与 `PaymentServiceImpl.updatePayment` 的 wrapper 更新无实体/set（或字段错配）；支付宝请求类用错；`addPayment` 已修拷贝方向但未写 `userId`/`paymentNo`/`payStatus` 默认值。
3. **越权与安全**：`SaTokenConfig` 未限制 `/api/cart/**`、`/api/main-order/**`、`/api/sub-order/**`、`/api/order-item/**`、`/api/payment/**`、`/api/review/**`、`/api/return-order/**` 的 device，任意登录身份均可调用；购物车归属校验已补，但主/子订单详情、子订单发货/收货、售后详情/审核、评价仍缺本人/商家归属校验；`addPayment`、`createReturnOrder` 未写当前 userId。
4. **状态机缺失**：订单取消直接逻辑删；子订单发货 `addSub` 仍用 insert；收货不改订单完成状态；售后审核/收货无完整状态流转；评价/售后创建未校验关联订单明细归属与订单完成状态。
5. **其它错误与规范**：`PaymentMappeer`、`OrderItemServiceimpl` 拼写不规范；`PaymentCreateDTO.TotalAmount` 字段首字母大写；`Cart`/`SubOrder`/`Payment` 等表无 `@TableLogic` 却按逻辑删理解；`trade` 接口无 `@OperationRecord`；`PaymentRefundDTO`、`OrderPageQueryDTO.amount`、`OrderCreateDTO.userId`、`SubOrderVO`/`MainOrderVO`/`PaymentCreateVO` 跨表字段未填充；`trade` 无 XML mapper；无测试。
6. **交易一致性**：下单/取消/支付回调/退款均无幂等键、分布式锁或库存乐观锁；退款无真实资金链路；售后签收直接置已退款。

## 依赖

`lingxin-common`、`lingxin-framework`、`lingxin-module-product`、`lingxin-module-member`、`mybatis-plus-spring-boot4-starter`、`alipay-sdk-java 4.11.54.ALL`、Lombok（optional）。（该模块当前未直接依赖 `spring-data-redis`。）
