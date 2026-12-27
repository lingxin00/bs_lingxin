package org.example.bs_lingxin.product.product.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.product.product.dto.ProductSkuPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductSku;

import java.util.List;

public interface ProductSkuService {

    PageResult<ProductSku> selectPageSku(ProductSkuPageQueryDTO productSkuPageQueryDTO);

    ProductSku selectId(Long id);

    List<ProductSku> selectProductId(ProductSkuPageQueryDTO productSkuPageQueryDTO);

    void addSku(ProductSkuSaveDTO productSkuSaveDTO);

    void updateSku(Long id, ProductSkuSaveDTO productSkuSaveDTO);

    void delectSku(Long id);
}
