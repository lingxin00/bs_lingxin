package org.example.bs_lingxin.product.promotion.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.promotion.dto.ProductPromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;
import org.example.bs_lingxin.product.promotion.service.ProductPromotionService;
import org.example.bs_lingxin.product.promotion.vo.ProductPromotionVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/product‑promotion")
public class ProductPromotionController {

    private final ProductPromotionService productPromotionService;

    public ProductPromotionController(ProductPromotionService productPromotionService) {
        this.productPromotionService = productPromotionService;
    }

    @GetMapping("/list")
    public Result<?> ProductPromotionList(@Valid @RequestParam ProductPromotionSaveDTO productPromotionSaveDTO){
        List<ProductPromotion> productPromotions = productPromotionService.selectList(productPromotionSaveDTO);
        return Result.success(productPromotions.stream().map(ProductPromotionVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> ProductPromotionId(@Valid @PathVariable Long id){
        ProductPromotion productPromotion = productPromotionService.selectId(id);
        return Result.success(new ProductPromotionVO(productPromotion));
    }

    @GetMapping("/listBySkuId")
    public Result<?> ProductPromotionStatus(@Valid @RequestParam ProductPromotionSaveDTO productPromotionSaveDTO){
        List<ProductPromotion> productPromotions = productPromotionService.selectSkuList(productPromotionSaveDTO);
        return Result.success(productPromotions.stream().map(ProductPromotionVO::new).collect(Collectors.toList()));
    }

    @PostMapping("/add")
    public Result<?> ProductPromotionAdd(@Valid @RequestParam ProductPromotionSaveDTO productPromotionSaveDTO){
        productPromotionService.addPromotion(productPromotionSaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> ProductPromotionDelete(@Valid @RequestParam ProductPromotionSaveDTO productPromotionSaveDTO){
        productPromotionService.deletePromotion(productPromotionSaveDTO);
        return Result.success();
    }

}
