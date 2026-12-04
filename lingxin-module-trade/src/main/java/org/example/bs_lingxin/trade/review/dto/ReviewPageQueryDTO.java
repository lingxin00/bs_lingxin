package org.example.bs_lingxin.trade.review.dto;

import lombok.Data;

import java.io.Serializable;
import org.example.bs_lingxin.common.dto.BasePageQueryDTO;

/**
 * 评价分页查询条件
 *
 * 数据方向：前端 → 后端（URL 查询参数）。按 SKU 分页检索商品评价。
 */
@Data
public class ReviewPageQueryDTO extends BasePageQueryDTO implements Serializable {

    //评价ID，精确匹配
    private Long id;
    //SKU ID，精确匹配
    private Long skuId;
    //评价用户ID，精确匹配
    private Long userId;
    //订单项ID，精确匹配
    private Long orderItemId;
    //父评价ID：查追评传此值，查初评传 null 并由 Service 补 is null 条件
    private Long parentReviewId;
    //评价类型 1初次评价 2追评
    private Integer reviewType;
    //星级评分，精确匹配
    private Integer rating;
    //展示状态 1正常展示 0管理员隐藏
    private Integer status;
}
