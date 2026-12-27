package org.example.bs_lingxin.product.product.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;
import org.example.bs_lingxin.product.product.service.ProductService;
import org.example.bs_lingxin.product.product.vo.ProductVO;
import org.springframework.web.bind.annotation.*;

/** 商品 SPU 接口：商品分页、详情及增删改 */
@Slf4j
@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 分页查询商品 */
    @GetMapping("/page")
    public Result<PageResult<ProductVO>> selectPage(@Valid @ModelAttribute ProductPageQueryDTO productPageQueryDTO){
        PageResult<Product> page = productService.selectPage(productPageQueryDTO);
        return Result.success(page.map(ProductVO::new));
    }

    /** 按 ID 查询商品详情 */
    @GetMapping("/{id}")
    public Result<ProductVO> selectId(@PathVariable Long id){
        Product product = productService.selectId(id);
        return Result.success(new ProductVO(product));
    }

    /** 新增商品 */
    @PostMapping("/add")
    public Result<Void> productAdd(@Valid @RequestBody ProductSaveDTO productSaveDTO){
        productService.productAdd(productSaveDTO);
        return Result.success();
    }

    /** 修改商品 */
    @PutMapping("/{id}")
    public Result<Void> productUpdate(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO productSaveDTO){
        productService.productUpdate(id, productSaveDTO);
        return Result.success();
    }

    /** 逻辑删除商品 */
    @DeleteMapping("/{id}")
    public Result<Void> productdelect(@PathVariable Long id){
        productService.productDelect(id);
        return Result.success();
    }

}
