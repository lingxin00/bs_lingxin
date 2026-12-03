package org.example.bs_lingxin.product.promotion.service;

import org.example.bs_lingxin.product.promotion.dto.ProductPromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductPromotionService {

    List<ProductPromotion> selectList(ProductPromotionSaveDTO productPromotionSaveDTO);

    ProductPromotion selectId(Long id);

    List<ProductPromotion> selectSkuList(ProductPromotionSaveDTO productPromotionSaveDTO);

    void addPromotion(ProductPromotionSaveDTO productPromotionSaveDTO);

    void deletePromotion(ProductPromotionSaveDTO productPromotionSaveDTO);
}
