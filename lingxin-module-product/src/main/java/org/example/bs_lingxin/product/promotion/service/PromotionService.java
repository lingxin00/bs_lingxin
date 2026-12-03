package org.example.bs_lingxin.product.promotion.service;

import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PromotionService {

    List<Promotion> selectPage(PromotionPageQueryDTO promotionPageQueryDTO);

    Promotion selectId(PromotionPageQueryDTO promotionPageQueryDTO);

    List<Promotion> selectPromotion(PromotionPageQueryDTO promotionPageQueryDTO);

    void addPromotion(PromotionSaveDTO promotionSaveDTO);

    void updatePromotion(PromotionSaveDTO promotionSaveDTO);

    void deletePromotion(Long id);
}
