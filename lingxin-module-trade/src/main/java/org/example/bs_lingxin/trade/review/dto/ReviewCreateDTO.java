package org.example.bs_lingxin.trade.review.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.bs_lingxin.trade.review.entity.Review;

import java.io.Serializable;
import java.util.List;

/**
 * 提交评价入参
 *
 * 数据方向：前端 → 后端。接收前端提交的评分、评价内容、图片和是否匿名，用于对订单明细发表评价。
 */
@Data
public class ReviewCreateDTO implements Serializable {
    @NotNull(message = "订单项id不能为空")
    private Long orderItemId;
    @NotNull(message = "评分不能为空")
    private Integer rating;
    private String content;
    private List<String> images;
    private Integer isAnonymous;

    /**
     * DTO 转实体：初评时由入参构造评价。
     * userId 由 Service 从 token 写入；reviewType=1、parentReviewId=null（初评）、status、isDeleted、createTime、updateTime 由 Service/框架填充。
     */
    public Review toEntity() {
        Review review = new Review();
        review.setOrderItemId(this.orderItemId);
        review.setRating(this.rating);
        review.setContent(this.content);
        review.setImages(this.images);
        review.setIsAnonymous(this.isAnonymous);
        return review;
    }
}
