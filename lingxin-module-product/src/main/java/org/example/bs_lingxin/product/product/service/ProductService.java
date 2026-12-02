package org.example.bs_lingxin.product.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;
import org.springframework.stereotype.Service;

@Service
public interface ProductService {

    IPage<Product> selectPage(ProductPageQueryDTO productPageQueryDTO);

    Product selecrId(Long id);

    void productAdd(ProductSaveDTO productSaveDTO);

    void productUpdate(ProductSaveDTO productSaveDTO);

    void productDelect(Long id);

}
