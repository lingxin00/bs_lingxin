package org.example.bs_lingxin.product.promotion.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;
import org.example.bs_lingxin.product.promotion.service.PromotionService;
import org.example.bs_lingxin.product.promotion.vo.PromotionVO;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/promotion")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping("/page")
    public Result<?> promotionPage(@Valid @RequestParam PromotionPageQueryDTO promotionPageQueryDTO){
        List<Promotion> promotions = promotionService.selectPage(promotionPageQueryDTO);
        return Result.success(promotions.stream().map(PromotionVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> promotionId(@Valid @RequestParam PromotionPageQueryDTO promotionPageQueryDTO){
        Promotion promotion = promotionService.selectId(promotionPageQueryDTO);
        return Result.success(new PromotionVO(promotion));
    }

    @GetMapping("/listValid")
    public Result<?> promotionStatus(@Valid @RequestParam PromotionPageQueryDTO promotionPageQueryDTO){
        List<Promotion> promotions = promotionService.selectPromotion(promotionPageQueryDTO);
        return Result.success(promotions.stream().map(PromotionVO::new).collect(Collectors.toList()));
    }

    @PostMapping("/add")
    public Result<?> promotionAdd(@Valid @RequestParam PromotionSaveDTO promotionSaveDTO){
        promotionService.addPromotion(promotionSaveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> promotionUpdate(@Valid @RequestParam PromotionSaveDTO promotionSaveDTO){
        promotionService.updatePromotion(promotionSaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> promotionDelete(@Valid @PathVariable Long id){
        promotionService.deletePromotion(id);
        return Result.success();
    }


}
