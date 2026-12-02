package org.example.bs_lingxin.product.product.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.example.bs_lingxin.product.product.entity.ProductSku;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * SKU 展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的 SKU 信息，含价格、库存和已售数量。
 * specAttrs / images 以 JSON 对象与数组形式返回，前端可直接解析。
 */
@Data
public class ProductSkuVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    private Long id;
    private Long productId;
    private String productName;
    private Map<String, Object> specAttrs;
    private String skuCode;
    private BigDecimal price;
    private BigDecimal marketPrice;
    private BigDecimal costPrice;
    private Integer stock;
    private Integer soldCount;
    private LocalDate productionDate;
    private Integer expiryDays;
    private LocalDate expirationDate;
    private Integer warningThreshold;
    private Integer isPromotion;
    private BigDecimal promotionPrice;
    private List<String> images;
    private BigDecimal weight;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 实体转 VO：只挑展示字段；productName 为扩展字段，实体无对应值，需调用方另行填充。
     */
    public ProductSkuVO(ProductSku sku) {
        this.id = sku.getId();
        this.productId = sku.getProductId();
        this.specAttrs = sku.getSpecAttrs();
        this.skuCode = sku.getSkuCode();
        this.price = sku.getPrice();
        this.marketPrice = sku.getMarketPrice();
        this.costPrice = sku.getCostPrice();
        this.stock = sku.getStock();
        this.soldCount = sku.getSoldCount();
        this.productionDate = sku.getProductionDate();
        this.expiryDays = sku.getExpiryDays();
        this.expirationDate = sku.getExpirationDate();
        this.warningThreshold = sku.getWarningThreshold();
        this.isPromotion = sku.getIsPromotion();
        this.promotionPrice = sku.getPromotionPrice();
        this.images = sku.getImages();
        this.weight = sku.getWeight();
        this.status = sku.getStatus();
        this.createTime = sku.getCreateTime();
    }
}
