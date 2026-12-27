package org.example.bs_lingxin.product.promotion.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;
import org.example.bs_lingxin.product.promotion.service.PromotionService;
import org.example.bs_lingxin.product.promotion.vo.PromotionVO;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** 促销活动接口：活动分页、详情、生效活动及增删改 */
@Slf4j
@RestController
@RequestMapping("/api/promotion")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /** 分页查询促销活动 */
    @GetMapping("/page")
    public Result<PageResult<PromotionVO>> promotionPage(@Valid @ModelAttribute PromotionPageQueryDTO promotionPageQueryDTO){
        PageResult<Promotion> page = promotionService.selectPage(promotionPageQueryDTO);
        return Result.success(page.map(PromotionVO::new));
    }

    /** 按 ID 查询活动详情 */
    @GetMapping("/{id}")
    public Result<PromotionVO> promotionId(@PathVariable Long id){
        Promotion promotion = promotionService.selectId(id);
        return Result.success(new PromotionVO(promotion));
    }

    /** 查询当前生效的促销活动 */
    @GetMapping("/listValid")
    public Result<List<PromotionVO>> promotionStatus(){
        List<Promotion> promotions = promotionService.selectPromotion();
        return Result.success(promotions.stream().map(PromotionVO::new).toList());
    }

    /** 新增促销活动 */
    @PostMapping("/add")
    public Result<Void> promotionAdd(@Valid @RequestBody PromotionSaveDTO promotionSaveDTO){
        promotionService.addPromotion(promotionSaveDTO);
        return Result.success();
    }

    /** 修改促销活动 */
    @PutMapping("/{id}")
    public Result<Void> promotionUpdate(@PathVariable Long id, @Valid @RequestBody PromotionSaveDTO promotionSaveDTO){
        promotionService.updatePromotion(id, promotionSaveDTO);
        return Result.success();
    }

    /** 删除促销活动 */
    @DeleteMapping("/{id}")
    public Result<Void> promotionDelete(@PathVariable Long id){
        promotionService.deletePromotion(id);
        return Result.success();
    }


}
