package org.example.bs_lingxin.product.product.service;

import org.example.bs_lingxin.product.product.dto.ProductImageSaveDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductSku;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductSkuService {

    List<ProductSku> selectPageSku(ProductSkuPageQueryDTO productSkuPageQueryDTO);

    ProductSku selectId(Long id);

    List<ProductSku> selectProductId(ProductSkuPageQueryDTO productSkuPageQueryDTO);

    void addSku(ProductSkuSaveDTO productSkuSaveDTO);

    void updateSku(ProductSkuSaveDTO productSkuSaveDTO);

    void delectSku(ProductSkuSaveDTO productSkuSaveDTO);
}
