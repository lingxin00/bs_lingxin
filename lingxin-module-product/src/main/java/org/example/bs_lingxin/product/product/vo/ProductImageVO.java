package org.example.bs_lingxin.product.product.vo;

import lombok.Data;
import org.example.bs_lingxin.product.product.entity.ProductImage;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商品图片展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的商品图片信息，isMain 标识主图。
 */
@Data
public class ProductImageVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    private Long id;
    private Long productId;
    private String imageUrl;
    private Integer isMain;
    private Integer sortOrder;

    /**
     * 实体转 VO：只挑展示字段
     */
    public ProductImageVO(ProductImage productImage) {
        this.id = productImage.getId();
        this.productId = productImage.getProductId();
        this.imageUrl = productImage.getImageUrl();
        this.isMain = productImage.getIsMain();
        this.sortOrder = productImage.getSortOrder();
    }
}
