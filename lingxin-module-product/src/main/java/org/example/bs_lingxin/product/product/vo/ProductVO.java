package org.example.bs_lingxin.product.product.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.example.bs_lingxin.product.product.entity.Product;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的商品详情，比数据库实体多 categoryName、merchantName 便于列表直接展示。
 */
@Data
public class ProductVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    private Long id;
    private String productName;
    private String productCode;
    private Long categoryId;
    private String categoryName;
    private Long merchantId;
    private String merchantName;
    private String brand;
    private String description;
    private String mainImage;
    private String detailHtml;
    private Integer status;
    private Integer sortOrder;
    private List<ProductImageVO> imageList;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 实体转 VO：只挑展示字段，isDeleted 等内部字段不外泄。
     * categoryName / merchantName / imageList 为扩展字段，实体无对应值，需调用方另行填充。
     */
    public ProductVO(Product product) {
        this.id = product.getId();
        this.productName = product.getProductName();
        this.productCode = product.getProductCode();
        this.categoryId = product.getCategoryId();
        this.merchantId = product.getMerchantId();
        this.brand = product.getBrand();
        this.description = product.getDescription();
        this.mainImage = product.getMainImage();
        this.detailHtml = product.getDetailHtml();
        this.status = product.getStatus();
        this.sortOrder = product.getSortOrder();
        this.createTime = product.getCreateTime();
    }
}
