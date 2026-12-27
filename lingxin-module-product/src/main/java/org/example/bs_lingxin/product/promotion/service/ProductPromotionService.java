package org.example.bs_lingxin.product.promotion.service;

import org.example.bs_lingxin.product.promotion.dto.ProductPromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;

import java.util.List;

public interface ProductPromotionService {

    List<ProductPromotion> selectList(Long promotionId);

    ProductPromotion selectId(Long id);

    List<ProductPromotion> selectSkuList(Long skuId);

    void addPromotion(ProductPromotionSaveDTO productPromotionSaveDTO);

    void deletePromotion(Long id);
}
