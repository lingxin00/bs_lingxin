package org.example.bs_lingxin.product.promotion.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;

import java.util.List;

public interface PromotionService {

    PageResult<Promotion> selectPage(PromotionPageQueryDTO promotionPageQueryDTO);

    Promotion selectId(Long id);

    List<Promotion> selectPromotion();

    void addPromotion(PromotionSaveDTO promotionSaveDTO);

    void updatePromotion(Long id, PromotionSaveDTO promotionSaveDTO);

    void deletePromotion(Long id);
}
