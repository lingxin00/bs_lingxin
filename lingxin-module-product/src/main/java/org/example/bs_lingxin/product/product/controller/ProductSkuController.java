package org.example.bs_lingxin.product.product.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.product.dto.ProductSkuPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductSku;
import org.example.bs_lingxin.product.product.service.ProductSkuService;
import org.example.bs_lingxin.product.product.vo.ProductSkuVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/product‑sku")
public class ProductSkuController {

    private final ProductSkuService productSkuService;

    public ProductSkuController(ProductSkuService productSkuService) {
        this.productSkuService = productSkuService;
    }

    @GetMapping("/page")
    public Result<?> ProductPage(@Valid @RequestParam ProductSkuPageQueryDTO productSkuPageQueryDTO){
        List<ProductSku> productSkus = productSkuService.selectPageSku(productSkuPageQueryDTO);
        return Result.success(productSkus.stream()
                .map(ProductSkuVO::new)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> ProductId(@PathVariable @Valid Long id){
        ProductSku productSku = productSkuService.selectId(id);
        return Result.success(new ProductSkuVO(productSku));
    }

    @GetMapping("/listByProductId")
    public Result<?> ProductList(@Valid @RequestParam ProductSkuPageQueryDTO productSkuPageQueryDTO){
        List<ProductSku> productSkus = productSkuService.selectProductId(productSkuPageQueryDTO);
        return Result.success(productSkus.stream()
                .map(ProductSkuVO::new)
                .collect(Collectors.toList()));
    }

    @PostMapping("/add")
    public Result<?> ProductSkuAdd(@Valid @RequestParam ProductSkuSaveDTO productSkuSaveDTO){
        productSkuService.addSku(productSkuSaveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> productSkuUpdate(@Valid @RequestParam ProductSkuSaveDTO productSkuSaveDTO){
        productSkuService.updateSku(productSkuSaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> ProductSkuDelete(@Valid @RequestParam ProductSkuSaveDTO productSkuSaveDTO){
        productSkuService.delectSku(productSkuSaveDTO);
        return Result.success();
    }
}
