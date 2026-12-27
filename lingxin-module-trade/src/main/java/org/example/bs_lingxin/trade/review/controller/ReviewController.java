package org.example.bs_lingxin.trade.review.controller;

import jakarta.validation.Valid;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.review.dto.ReviewAddReplyDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewCreateDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewPageQueryDTO;
import org.example.bs_lingxin.trade.review.dto.ReviewStatusDTO;
import org.example.bs_lingxin.trade.review.service.ReviewService;
import org.example.bs_lingxin.trade.review.vo.ReviewVO;
import org.springframework.web.bind.annotation.*;

/** 商品评价接口：评价、追评、列表、详情、状态及删除 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }


    /** 提交商品初评 */
    @PostMapping("/create")
    public Result<Void> createReview(@Valid @RequestBody ReviewCreateDTO reviewCreateDTO) {
        reviewService.createReview(reviewCreateDTO);
        return Result.success();
    }

    /** 对评价追加追评 */
    @PostMapping("/add-reply")
    public Result<Void> addReply(@Valid @RequestBody ReviewAddReplyDTO reviewAddReplyDTO) {
        reviewService.replyReview(reviewAddReplyDTO);
        return Result.success();
    }

    /** 分页查询商品评价列表 */
    @GetMapping("/list")
    public Result<PageResult<ReviewVO>> reviewPage(@Valid @ModelAttribute ReviewPageQueryDTO reviewPageQueryDTO) {
        return Result.success(reviewService.selectPage(reviewPageQueryDTO).map(ReviewVO::new));
    }

    /** 按 ID 查询评价详情 */
    @GetMapping("/{id}")
    public Result<ReviewVO> selectId(@PathVariable Long id) {
        return Result.success(new ReviewVO(reviewService.selectId(id)));
    }

    /** 管理员隐藏或显示评价 */
    @PutMapping("/{id}/status")
    public Result<Void> selectstatus(@PathVariable Long id, @Valid @RequestBody ReviewStatusDTO reviewStatusDTO) {
        reviewService.selectIdStatus(id, reviewStatusDTO);
        return Result.success();
    }

    /** 逻辑删除评价 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteId(id);
        return Result.success();
    }

}
