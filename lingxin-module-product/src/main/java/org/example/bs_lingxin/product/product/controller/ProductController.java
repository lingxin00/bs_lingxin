package org.example.bs_lingxin.product.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;
import org.example.bs_lingxin.product.product.service.ProductService;
import org.example.bs_lingxin.product.product.vo.ProductVO;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/page")
    public Result<?> selectPage(@Valid @RequestParam ProductPageQueryDTO productPageQueryDTO){
        IPage<Product> productIPage = productService.selectPage(productPageQueryDTO);
        List<ProductVO> records = productIPage.getRecords().stream()
                .map(ProductVO::new)
                .collect(Collectors.toList());
        return Result.success(buildPage(records, productIPage.getTotal(), productIPage.getCurrent(), productIPage.getSize()));
    }

    @GetMapping("/{id}")
    public Result<?> selectId(@PathVariable Long id){
        Product product = productService.selecrId(id);
        return Result.success(new ProductVO(product));
    }

    @PostMapping("/add")
    public Result<?> productAdd(@Valid @RequestParam ProductSaveDTO productSaveDTO){
        productService.productAdd(productSaveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> productUpdate(@Valid @RequestParam ProductSaveDTO productSaveDTO){
        productService.productUpdate(productSaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> productdelect(@PathVariable Long id){
        productService.productDelect(id);
        return Result.success();
    }

    /**
     * 拼装分页返回结构，与 MerchantController.selectPage 保持一致
     */
    private Map<String, Object> buildPage(List<?> records, Long total, Long current, Long size) {
        long pages = 0L;
        if (total != null && total > 0) {
            pages = total % size == 0 ? total / size : total / size + 1;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        // 空结果也是正常业务，返回空列表 + total=0，不当作错误
        map.put("total", total == null ? 0L : total);
        map.put("pages", pages);
        map.put("current", current);
        map.put("size", size);
        return map;
    }
}
