package org.example.bs_lingxin.product.product.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.product.dto.ProductSkuPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductSku;
import org.example.bs_lingxin.product.product.service.ProductSkuService;
import org.example.bs_lingxin.product.product.vo.ProductSkuVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 商品 SKU 接口：SKU 分页、详情及增删改 */
@Slf4j
@RestController
@RequestMapping("/api/product-sku")
public class ProductSkuController {

    private final ProductSkuService productSkuService;

    public ProductSkuController(ProductSkuService productSkuService) {
        this.productSkuService = productSkuService;
    }

    /** 分页查询商品 SKU */
    @GetMapping("/page")
    public Result<PageResult<ProductSkuVO>> productPage(@Valid @ModelAttribute ProductSkuPageQueryDTO productSkuPageQueryDTO){
        PageResult<ProductSku> page = productSkuService.selectPageSku(productSkuPageQueryDTO);
        return Result.success(page.map(ProductSkuVO::new));
    }

    /** 按 ID 查询 SKU 详情 */
    @GetMapping("/{id}")
    public Result<ProductSkuVO> productId(@PathVariable Long id){
        ProductSku productSku = productSkuService.selectId(id);
        return Result.success(new ProductSkuVO(productSku));
    }

    /** 按商品 ID 查询 SKU 列表 */
    @GetMapping("/listByProductId")
    public Result<List<ProductSkuVO>> productList(@Valid @ModelAttribute ProductSkuPageQueryDTO productSkuPageQueryDTO){
        List<ProductSku> productSkus = productSkuService.selectProductId(productSkuPageQueryDTO);
        return Result.success(productSkus.stream()
                .map(ProductSkuVO::new)
                .toList());
    }

    /** 新增商品 SKU */
    @PostMapping("/add")
    public Result<Void> productSkuAdd(@Valid @RequestBody ProductSkuSaveDTO productSkuSaveDTO){
        productSkuService.addSku(productSkuSaveDTO);
        return Result.success();
    }

    /** 修改商品 SKU */
    @PutMapping("/{id}")
    public Result<Void> productSkuUpdate(@PathVariable Long id, @Valid @RequestBody ProductSkuSaveDTO productSkuSaveDTO){
        productSkuService.updateSku(id, productSkuSaveDTO);
        return Result.success();
    }

    /** 删除商品 SKU */
    @DeleteMapping("/{id}")
    public Result<Void> productSkuDelete(@PathVariable Long id){
        productSkuService.delectSku(id);
        return Result.success();
    }
}
