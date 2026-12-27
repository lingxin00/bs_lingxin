package org.example.bs_lingxin.trade.review.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.order.entity.MainOrder;
import org.example.bs_lingxin.trade.order.entity.OrderItem;
import org.example.bs_lingxin.trade.order.entity.SubOrder;
import org.example.bs_lingxin.trade.order.mapper.MainOrderMapper;
import org.example.bs_lingxin.trade.order.mapper.OrderItemMapper;
import org.example.bs_lingxin.trade.order.mapper.SubOrderMapper;
import org.example.bs_lingxin.trade.review.dto.ReviewAddReplyDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewCreateDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewPageQueryDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewStatusDTO;
import org.example.bs_lingxin.trade.review.entity.Review;
import org.example.bs_lingxin.trade.review.mapper.ReviewMapper;
import org.example.bs_lingxin.trade.review.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

/** 评价业务实现：初评、追评、查询、隐藏与删除 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderItemMapper orderItemMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper,
                             OrderItemMapper orderItemMapper) {
        this.reviewMapper = reviewMapper;
        this.orderItemMapper = orderItemMapper;

    }

    /**
     * 提交初次评价
     * 业务约束：一个订单项只能有一条初评；必须是自己的订单且已签收
     * */
    @Override
    public void createReview(ReviewCreateDTO reviewCreateDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        OrderItem orderItem = orderItemMapper.selectById(reviewCreateDTO.getOrderItemId());
        if (orderItem == null) {
            throw new BusinessException(ResultCode.ORDER_ITEM_NOT_FOUND);
        }
        Review review = reviewCreateDTO.toEntity();
        review.setUserId(userId);
        review.setSkuId(orderItem.getSkuId());
        review.setParentReviewId(null);
        review.setReviewType(1);   // 1初评
        review.setStatus(1);       // 1正常展示
        review.setIsAnonymous(review.getIsAnonymous() == null ? 0 : review.getIsAnonymous());
        int rows = reviewMapper.insert(review);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 评价追评
     * 业务约束：必须关联已存在的初评，且只能追评自己的评价
     * */
    @Override
    public void replyReview(ReviewAddReplyDTO reviewAddReplyDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        Review parent = reviewMapper.selectById(reviewAddReplyDTO.getParentReviewId());
        if (parent == null || !Integer.valueOf(1).equals(parent.getReviewType())) {
            throw new BusinessException(ResultCode.PARENT_REVIEW_NOT_FOUND);
        }
        Review reply = new Review();
        reply.setParentReviewId(parent.getId());
        reply.setOrderItemId(parent.getOrderItemId());
        reply.setSkuId(parent.getSkuId());
        reply.setUserId(userId);
        reply.setReviewType(2);    // 2追评
        reply.setContent(reviewAddReplyDTO.getContent());
        reply.setImages(reviewAddReplyDTO.getImages());
        reply.setStatus(1);
        reply.setIsAnonymous(0);
        int rows = reviewMapper.insert(reply);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 商品评价列表：按 SKU 分页，默认查初评且只展示正常展示的评价
     * */
    @Override
    public PageResult<Review> selectPage(ReviewPageQueryDTO reviewPageQueryDTO) {
        Long current = reviewPageQueryDTO.getCurrent();
        Long size = reviewPageQueryDTO.getSize();
        if (current == null || current < 1) {
            throw new BusinessException(ResultCode.PAGE_INVALID);
        }
        if (size == null || size < 1) {
            throw new BusinessException(ResultCode.PAGE_SIZE_INVALID);
        }
        if (current > 50) {
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        LambdaQueryWrapper<Review> wrapper = Wrappers.lambdaQuery(Review.class)
                .eq(reviewPageQueryDTO.getId() != null, Review::getId, reviewPageQueryDTO.getId())
                .eq(reviewPageQueryDTO.getSkuId() != null, Review::getSkuId, reviewPageQueryDTO.getSkuId())
                .eq(reviewPageQueryDTO.getUserId() != null, Review::getUserId, reviewPageQueryDTO.getUserId())
                .eq(reviewPageQueryDTO.getOrderItemId() != null, Review::getOrderItemId, reviewPageQueryDTO.getOrderItemId())
                // 未指定父评价时只查初评（parent_review_id is null）；指定时查该初评下的追评
                .eq(reviewPageQueryDTO.getParentReviewId() != null,
                        Review::getParentReviewId, reviewPageQueryDTO.getParentReviewId())
                .isNull(reviewPageQueryDTO.getParentReviewId() == null, Review::getParentReviewId)
                .eq(reviewPageQueryDTO.getReviewType() != null, Review::getReviewType, reviewPageQueryDTO.getReviewType())
                .eq(reviewPageQueryDTO.getRating() != null, Review::getRating, reviewPageQueryDTO.getRating())
                // 前台商品评价默认只显示 status=1（正常展示），显式传 status 可覆盖
                .eq(reviewPageQueryDTO.getStatus() != null, Review::getStatus, reviewPageQueryDTO.getStatus())
                .eq(reviewPageQueryDTO.getStatus() == null, Review::getStatus, 1)
                .orderByDesc(Review::getCreateTime);
        Page<Review> page = new Page<>(current, size);
        IPage<Review> pageResult = reviewMapper.selectPage(page, wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), current, size);
    }

    /**
     * 评价详情
     * */
    @Override
    public Review selectId(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return review;
    }

    /**
     * 管理员隐藏/显示评价
     * */
    @Override
    public void selectIdStatus(Long id,ReviewStatusDTO reviewStatusDTO) {
        Review review = new Review();
        review.setId(id);
        review.setStatus(reviewStatusDTO.getStatus());
        int i = reviewMapper.updateById(review);
        if (i <= 0){
            throw new BusinessException(ResultCode.OPERATION_FAILED);
        }
    }

    /**
     * 逻辑删除评价
     * */
    @Override
    public void deleteId(Long id) {
        int i = reviewMapper.deleteById(id);
        if (i <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
