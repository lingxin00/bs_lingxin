package org.example.bs_lingxin.product.promotion.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 活动SKU关联新增入参
 *
 * 数据方向：前端 → 后端。把某个SKU绑定到促销活动上，并设置专属活动价与限购数。
 */
@Data
public class ProductPromotionSaveDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    //关联ID：为空走新增，有值走修改
    private Long id;

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    @NotNull(message = "活动ID不能为空")
    private Long promotionId;

    @NotNull(message = "活动价不能为空")
    @DecimalMin(value = "0", message = "活动价不能小于0")
    private BigDecimal promotionPrice;

    //单人限购数量，null表示不限购
    @Min(value = 1, message = "限购数量不能小于1")
    private Integer limitQuantity;

    /**
     * DTO 转实体：把 SKU 绑定到活动时由入参构造关联实体。
     * createTime 由框架填充，不在此设置；id 为空走新增，有值走修改。
     */
    public ProductPromotion toEntity() {
        ProductPromotion productPromotion = new ProductPromotion();
        productPromotion.setId(this.id);
        productPromotion.setSkuId(this.skuId);
        productPromotion.setPromotionId(this.promotionId);
        productPromotion.setPromotionPrice(this.promotionPrice);
        productPromotion.setLimitQuantity(this.limitQuantity);
        return productPromotion;
    }
}
