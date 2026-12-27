package org.example.bs_lingxin.product.product.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;

public interface ProductService {

    PageResult<Product> selectPage(ProductPageQueryDTO productPageQueryDTO);

    Product selectId(Long id);

    void productAdd(ProductSaveDTO productSaveDTO);

    void productUpdate(Long id, ProductSaveDTO productSaveDTO);

    void productDelect(Long id);

}
