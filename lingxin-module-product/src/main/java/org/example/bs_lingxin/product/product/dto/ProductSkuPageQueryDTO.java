package org.example.bs_lingxin.product.product.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.example.bs_lingxin.common.dto.BasePageQueryDTO;

/**
 * SKU 分页查询条件
 *
 * 数据方向：前端 → 后端（URL 查询参数）。
 */
@Data
public class ProductSkuPageQueryDTO extends BasePageQueryDTO implements Serializable {

    /** 所属商品ID（精确匹配） */
    private Long productId;

    /** SKU编码（精确匹配） */
    private String skuCode;

    /** 状态：1上架 0下架 */
    private Integer status;

    /** 是否参与促销：1参与活动 0普通商品 */
    private Integer isPromotion;

    /** 正常售价 - 最低价（含） */
    private BigDecimal priceMin;

    /** 正常售价 - 最高价（含） */
    private BigDecimal priceMax;

    /** 当前库存 - 最小值（含），可用于筛选库存不足 */
    private Integer stockMin;

    /** 当前库存 - 最大值（含） */
    private Integer stockMax;

    /** 生产日期 - 起（含） */
    private LocalDate productionDateStart;

    /** 生产日期 - 止（含） */
    private LocalDate productionDateEnd;

    /** 到期日期 - 起（含），临期查询用 */
    private LocalDate expirationDateStart;

    /** 到期日期 - 止（含），临期查询用 */
    private LocalDate expirationDateEnd;

    /** 临期预警天数（按该天数筛选预警 SKU，表默认 7 天） */
    private Integer warningThreshold;

    /** 创建时间 - 起（含） */
    private LocalDateTime createTimeStart;

    /** 创建时间 - 止（含） */
    private LocalDateTime createTimeEnd;
}
