package org.example.bs_lingxin.trade.review.controller;

import jakarta.validation.Valid;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.review.dto.ReviewAddReplyDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewCreateDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewPageQueryDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewStatusDTO;
import org.example.bs_lingxin.trade.review.entity.Review;
import org.example.bs_lingxin.trade.review.service.ReviewService;
import org.example.bs_lingxin.trade.review.vo.ReviewVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }


    @PostMapping("/create")
    public Result<?> createReview(@Valid @RequestBody ReviewCreateDTO reviewCreateDTO) {
        reviewService.createReview(reviewCreateDTO);
        return Result.success();
    }

    @PostMapping("/add-reply")
    public Result<?> addReply(@Valid @RequestBody ReviewAddReplyDTO reviewAddReplyDTO) {
        reviewService.replyReview(reviewAddReplyDTO);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<?> reviewPage(@Valid @RequestBody ReviewPageQueryDTO reviewPageQueryDTO) {
        List<Review> reviews = reviewService.selectPage(reviewPageQueryDTO);
        return Result.success(reviews.stream().map(ReviewVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> selectId(@PathVariable @Valid Long id) {
        Review review = reviewService.selectId(id);
        return Result.success(new ReviewVO(review));
    }

    @PutMapping("/{id}/status")
    public Result<?> selectstatus(@PathVariable @Valid Long id, @Valid @RequestBody ReviewStatusDTO reviewStatusDTO) {
        reviewService.selectIdStatus(id,reviewStatusDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteReview(@PathVariable @Valid Long id) {
        reviewService.deleteId(id);
        return Result.success();
    }

}
