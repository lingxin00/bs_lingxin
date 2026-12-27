# lingxin-module-product

商品中心模块：分类、商品、商品图片、SKU、营销活动、活动-SKU 关联。各子域均已实现 Controller / Service / Mapper，分类、商品、活动带 Redis 缓存（写操作后删除缓存，下次读回源重建）。

## 目录（包 `org.example.bs_lingxin.product` 下）

| 子包 | 内容 |
|---|---|
| `category` | `CategoryController("/api/category")`、`CategoryServiceImpl`、`CategoryMapper`、`Category`、`CategoryPageQueryDTO/CategorySaveDTO/CategoryVO` |
| `product` | `ProductController("/api/product")`、`ProductServiceImpl`、`ProductMapper`、`Product`、`ProductPageQueryDTO/ProductSaveDTO/ProductVO` |
| `productImage` | `ProductImageController("/api/product-image")`、`ProductImageServiceImpl`、`ProductImageMapper`、`ProductImage`、`ProductImageSaveDTO` |
| `productSku` | `ProductSkuController("/api/product-sku")`、`ProductSkuServiceImpl`、`ProductSkuMapper`、`ProductSku`、`ProductSkuPageQueryDTO/ProductSkuSaveDTO/ProductSkuVO` |
| `promotion` | `PromotionController("/api/promotion")`、`PromotionServiceImpl`、`PromotionMapper`、`Promotion`、`PromotionPageQueryDTO/PromotionSaveDTO/PromotionVO`；`ProductPromotionController("/api/product-promotion")`、`ProductPromotionServiceImpl`、`ProductPromotionMapper`、`ProductPromotion`、`ProductPromotionSaveDTO/ProductPromotionVO` |

## 接口约定

- 路径统一使用 ASCII `-`（此前 U+2011 非 ASCII 连字符问题已修复）。
- 写操作统一 `@Valid @RequestBody`（JSON）；`PUT`/`DELETE` 的 id 使用 `@PathVariable`；列表/分页查询使用 `@Valid @ModelAttribute`（query 参数）。
- 分页接口统一返回 `PageResult<T>`：`{records,total,current,size,pages}`，空页返回空 `records`，不再抛业务异常。
- 列表接口空结果返回空列表；按 ID 查询不到时仍抛业务异常（如 `CATEGORY_NOT_FOUND`、`PRODUCT_NOT_FOUND`、`DATA_EMPTY`）。

## 分类 `/api/category`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/tree` | `@Valid @ModelAttribute CategoryPageQueryDTO`；读 Redis hash `category:all`（未命中整表加载，TTL 10 分钟 + 随机 1~10 分钟）；parentId 为空返回全量，传 parentId 返回该分类的**完整子树**（不含父节点本身，找不到父节点抛 `CATEGORY_NOT_FOUND`），返回 `List<CategoryVO>` 树（`children`） |
| GET | `/page` | `@Valid @ModelAttribute CategoryPageQueryDTO`；MP 分页（`current>50` 抛 `PAGE_TOO_LARGE`），条件 parentId/id/status 等值 + categoryName/categoryCode 模糊，无排序，返回 `PageResult<CategoryVO>` |
| GET | `/{id}` | 先读 hash，未命中查库（`CATEGORY_NOT_FOUND`），返回 `CategoryVO` |
| POST | `/add` | `@Valid @RequestBody CategorySaveDTO`，insert 后删除整个 hash 缓存 |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody CategorySaveDTO`；校验存在后 update，删除整个 hash 缓存 |
| DELETE | `/{id}` | `@PathVariable Long id`；校验存在后逻辑删除，删除整个 hash 缓存 |

缓存：`RedisTemplate` opsForHash，cache key `category:all`；仅在整表加载时写 hash 并设置 TTL；新增/修改/删除直接删除 key，避免 DTO 中未传字段的 null 覆盖缓存。

## 商品 `/api/product`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/page` | `@Valid @ModelAttribute ProductPageQueryDTO`；MP 分页（`current>50` 抛 `PAGE_TOO_LARGE`），条件 id/productCode/categoryId/merchantId/status 等值 + productName/brand/description 模糊，返回 `PageResult<ProductVO>` |
| GET | `/{id}` | 先读 Redis `product:detail:<id>`（TTL `1 + ThreadLocalRandom.nextInt(1,21)` 分钟），未命中查库（`PRODUCT_NOT_FOUND`）并写缓存，返回 `ProductVO` |
| POST | `/add` | `@Valid @RequestBody ProductSaveDTO`，insert |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody ProductSaveDTO`；先校验存在，update 后删除详情缓存 |
| DELETE | `/{id}` | `@PathVariable Long id`；先校验存在，逻辑删除并删除详情缓存 |

## 商品图片 `/api/product-image`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/listByProductId` | `@RequestParam Long productId`，返回 `List<ProductImageVO>`，无数据返回空列表 |
| GET | `/{id}` | 详情，查不到抛 `DATA_EMPTY` |
| POST | `/add` | `@Valid @RequestBody ProductImageSaveDTO` |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody ProductImageSaveDTO` |
| DELETE | `/{id}` | `@PathVariable Long id`，deleteById |

## SKU `/api/product-sku`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/page` | `@Valid @ModelAttribute ProductSkuPageQueryDTO`；条件：productId/skuCode/status/isPromotion、price/stock 区间、productionDate/expirationDate 区间、createTime 区间，`order by create_time desc`；返回 `PageResult<ProductSkuVO>`（`current>50` 抛 `PAGE_TOO_LARGE`） |
| GET | `/{id}` | 详情，查不到抛 `PRODUCT_NOT_FOUND`，返回 `ProductSkuVO` |
| GET | `/listByProductId` | `@Valid @ModelAttribute ProductSkuPageQueryDTO` 按条件查 SKU 列表，无数据返回空列表 |
| POST | `/add` | `@Valid @RequestBody ProductSkuSaveDTO` |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody ProductSkuSaveDTO` |
| DELETE | `/{id}` | `@PathVariable Long id`，逻辑删除 |

SKU 字段：`specAttrs`（`Map<String,Object>`，JacksonTypeHandler）、`images`（`List<String>`，JacksonTypeHandler）、`price/marketPrice/costPrice`、`stock/soldCount`、`productionDate/expiryDays/expirationDate/warningThreshold`、`isPromotion/promotionPrice`、`weight/status`，`isDeleted` 逻辑删除。

## 营销活动 `/api/promotion`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/page` | `@Valid @ModelAttribute PromotionPageQueryDTO`；MP 分页，返回 `PageResult<PromotionVO>`，空页返回空 `records` |
| GET | `/{id}` | `@PathVariable Long id`；先读 Redis `promotion:<id>`（TTL `1 + ThreadLocalRandom.nextInt(1,21)` 分钟），未命中查库（`DATA_EMPTY`）并写缓存，返回 `PromotionVO` |
| GET | `/listValid` | 有效活动列表（`status=1` 且 `now ∈ [startTime,endTime]`，按 `createTime desc`），Redis key `promotion:valid` 缓存 `List`（TTL 同上），无数据返回空列表且不缓存空结果；返回 `List<PromotionVO>` |
| POST | `/add` | `@Valid @RequestBody PromotionSaveDTO`，insert 后删除 `promotion:valid` |
| PUT | `/{id}` | `@PathVariable Long id` + `@Valid @RequestBody PromotionSaveDTO`；update 后删除 `promotion:<id>` 与 `promotion:valid` |
| DELETE | `/{id}` | `@PathVariable Long id`，逻辑删除并删除两个缓存 |

活动字段：`promotionName/promotionCode/promotionType(1满减2折扣3秒杀4优惠券)/ruleConfig(Map, JacksonTypeHandler)/startTime/endTime/status(0未开始1进行中2结束3取消)`。

## 活动-SKU 关联 `/api/product-promotion`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/list` | `@RequestParam(required=false) Long promotionId`，返回 `List<ProductPromotionVO>`，空返回空列表 |
| GET | `/{id}` | `@PathVariable Long id`，返回 `ProductPromotionVO`，查不到抛 `DATA_EMPTY` |
| GET | `/listBySkuId` | `@RequestParam(required=false) Long skuId`，返回 `List<ProductPromotionVO>`，空返回空列表 |
| POST | `/add` | `@Valid @RequestBody ProductPromotionSaveDTO`（`skuId @NotNull`、`promotionId @NotNull`、`promotionPrice @NotNull @DecimalMin(0)`、`limitQuantity @Min(1)`），insert |
| DELETE | `/{id}` | `@PathVariable Long id`，deleteById（物理删除，表无 `@TableLogic`） |

`ProductPromotion`：`id/skuId/promotionId/promotionPrice/limitQuantity/createTime`。

## 已知问题 / 可继续优化

1. **跨表字段未填充**：`ProductVO`（categoryName/merchantName/imageList）、`ProductSkuVO.productName`、`PromotionVO.skuCount`、`ProductPromotionVO`（productName/skuCode/specAttrs/originalPrice/promotionName）均未由查询填充，前端只能用 ID。
2. **营销校验缺失**：活动-SKU 绑定不校验 SKU/活动是否存在、SKU 是否属于同一商家/商品、限购与活动时间；`ProductPromotionServiceImpl.addPromotion` 直接 insert，可能重复绑定；`ProductPromotionVO` 跨表查询可一次 JOIN 完成。
3. **缓存细节**：商品新增不主动清理/预热缓存；活动新增只清 `promotion:valid` 不预热；分类 `/tree` 整表进内存后再组装，分类量大时需优化；TTL 随机抖动只用于防雪崩，可改用统一工具封装。
4. **跨模块能力**：库存扣减/回滚、SKU 与活动校验、供 trade 调用的 `ProductApi`、商品审核与上架流程、图片/SKU 与商品归属校验均未实现（当前 trade 只能直接依赖本模块实体/Mapper）。
5. **命名/规范**：`CategoryServiceImpl` 中仍有 `selectcategory`/`selectCategory` 新旧方法并存；`ProductImageServiceImpl` 有 `ProductImagecopy` 等拼写不统一；无 `@OperationRecord`、无单元测试；`OrderCreate` 走 trade 时无幂等与库存锁。
6. **事务**：分类/商品/活动的 写库+删缓存 不在同一事务/延时双删策略内，极端并发下读到旧值；可在写后延迟双删或使用缓存版本号。

## 依赖

`lingxin-common`、`lingxin-framework`、`mybatis-plus-spring-boot4-starter`、`spring-data-redis`、Lombok（optional）。
