package org.example.bs_lingxin.product.product.service;


import org.example.bs_lingxin.product.product.dto.ProductImageSaveDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductImage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductImageService {
    List<ProductImage> selectSpuId(Long productId);

    ProductImage selectId(Long id);

    void addImage(ProductImageSaveDTO productImageSaveDTO);

    void updateImage(ProductImageSaveDTO productImageSaveDTO);

    void delectImage(Long id);

}
