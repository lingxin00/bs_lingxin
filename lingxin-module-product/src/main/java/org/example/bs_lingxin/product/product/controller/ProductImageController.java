package org.example.bs_lingxin.product.product.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.product.dto.ProductImageSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductImage;
import org.example.bs_lingxin.product.product.service.ProductImageService;
import org.example.bs_lingxin.product.product.vo.ProductImageVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 商品图片接口：按商品查图及图片增删改 */
@Slf4j
@RestController
@RequestMapping("/api/product-image")
public class ProductImageController {

    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    /** 按商品 ID 查询图片列表 */
    @GetMapping("/listByProductId")
    public Result<List<ProductImageVO>> selectProductImage(@RequestParam Long productId){
        List<ProductImage> productImages = productImageService.selectSpuId(productId);
        return Result.success(productImages.stream()
                .map(ProductImageVO::new)
                .toList());
    }

    /** 按 ID 查询单张图片详情 */
    @GetMapping("/{id}")
    public Result<ProductImageVO> selectImage(@PathVariable Long id){
        ProductImage productImage = productImageService.selectId(id);
        return Result.success(new ProductImageVO(productImage));
    }

    /** 新增商品图片 */
    @PostMapping("/add")
    public Result<Void> addImage(@Valid @RequestBody ProductImageSaveDTO productImageSaveDTO){
        productImageService.addImage(productImageSaveDTO);
        return Result.success();
    }

    /** 修改商品图片 */
    @PutMapping("/{id}")
    public Result<Void> updateImage(@PathVariable Long id, @Valid @RequestBody ProductImageSaveDTO productImageSaveDTO){
        productImageService.updateImage(id, productImageSaveDTO);
        return Result.success();
    }

    /** 删除商品图片 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteImage(@PathVariable Long id){
        productImageService.delectImage(id);
        return Result.success();
    }
}
