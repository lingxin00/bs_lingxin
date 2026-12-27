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

/** 活动商品关联接口：查询活动绑定 SKU 及绑定解绑 */
@Slf4j
@RestController
@RequestMapping("/api/product-promotion")
public class ProductPromotionController {

    private final ProductPromotionService productPromotionService;

    public ProductPromotionController(ProductPromotionService productPromotionService) {
        this.productPromotionService = productPromotionService;
    }

    /** 查询活动绑定的 SKU 列表 */
    @GetMapping("/list")
    public Result<List<ProductPromotionVO>> productPromotionList(@RequestParam(required = false) Long promotionId){
        List<ProductPromotion> productPromotions = productPromotionService.selectList(promotionId);
        return Result.success(productPromotions.stream().map(ProductPromotionVO::new).toList());
    }

    /** 按关联 ID 查询活动绑定详情 */
    @GetMapping("/{id}")
    public Result<ProductPromotionVO> productPromotionId(@PathVariable Long id){
        ProductPromotion productPromotion = productPromotionService.selectId(id);
        return Result.success(new ProductPromotionVO(productPromotion));
    }

    /** 按 SKU ID 查询所属活动绑定 */
    @GetMapping("/listBySkuId")
    public Result<List<ProductPromotionVO>> productPromotionStatus(@RequestParam(required = false) Long skuId){
        List<ProductPromotion> productPromotions = productPromotionService.selectSkuList(skuId);
        return Result.success(productPromotions.stream().map(ProductPromotionVO::new).toList());
    }

    /** 绑定 SKU 至促销活动 */
    @PostMapping("/add")
    public Result<Void> productPromotionAdd(@Valid @RequestBody ProductPromotionSaveDTO productPromotionSaveDTO){
        productPromotionService.addPromotion(productPromotionSaveDTO);
        return Result.success();
    }

    /** 解绑 SKU 与促销活动 */
    @DeleteMapping("/{id}")
    public Result<Void> productPromotionDelete(@PathVariable Long id){
        productPromotionService.deletePromotion(id);
        return Result.success();
    }

}
