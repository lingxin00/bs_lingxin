package org.example.bs_lingxin.trade.review.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.trade.review.dto.ReviewAddReplyDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewCreateDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewPageQueryDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewStatusDTO;
import org.example.bs_lingxin.trade.review.entity.Review;

public interface ReviewService {

    void createReview(ReviewCreateDTO reviewCreateDTO);

    void replyReview(ReviewAddReplyDTO reviewAddReplyDTO);

    PageResult<Review> selectPage(ReviewPageQueryDTO reviewPageQueryDTO);

    Review selectId(Long id);

    void selectIdStatus(Long id, ReviewStatusDTO reviewStatusDTO);

    void deleteId(Long id);
}
