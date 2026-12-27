package org.example.bs_lingxin.product.product.service;

import org.example.bs_lingxin.product.product.dto.ProductImageSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductImage;

import java.util.List;

public interface ProductImageService {
    List<ProductImage> selectSpuId(Long productId);

    ProductImage selectId(Long id);

    void addImage(ProductImageSaveDTO productImageSaveDTO);

    void updateImage(Long id, ProductImageSaveDTO productImageSaveDTO);

    void delectImage(Long id);

}
