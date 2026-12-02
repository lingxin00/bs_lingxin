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
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/product‑image")
public class ProductImageController {

    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    @GetMapping("/listByProductId")
    public Result<?> selectProductImage(@Valid @RequestParam ProductImageSaveDTO productImageSaveDTO){
        List<ProductImage> productImages = productImageService.selectSpuId(productImageSaveDTO.getProductId());
        return Result.success(productImages.stream()
                .map(ProductImageVO::new)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> selectImage(@PathVariable @Valid Long id){
        ProductImage productImage = productImageService.selectId(id);
        return Result.success(new ProductImageVO(productImage));
    }

    @PostMapping("/add")
    public Result<?> addImage(@Valid @RequestParam ProductImageSaveDTO productImageSaveDTO){
        productImageService.addImage(productImageSaveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> updateImage(@Valid @RequestParam ProductImageSaveDTO productImageSaveDTO){
        productImageService.updateImage(productImageSaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteImage(@PathVariable @Valid Long id){
        productImageService.delectImage(id);
        return Result.success();
    }
}
