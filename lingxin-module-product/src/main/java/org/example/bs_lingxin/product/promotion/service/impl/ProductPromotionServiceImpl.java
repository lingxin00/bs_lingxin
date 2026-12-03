package org.example.bs_lingxin.product.promotion.service.impl;

import org.example.bs_lingxin.product.promotion.dto.ProductPromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;
import org.example.bs_lingxin.product.promotion.mapper.ProductPromotionMapper;
import org.example.bs_lingxin.product.promotion.service.ProductPromotionService;

import java.util.List;

public class ProductPromotionServiceImpl implements ProductPromotionService {

    private final ProductPromotionMapper productPromotionMapper;

    public ProductPromotionServiceImpl(ProductPromotionMapper productPromotionMapper) {
        this.productPromotionMapper = productPromotionMapper;
    }

    /**
     * 获取活动绑定的SKU列表
     * */
    @Override
    public List<ProductPromotion> selectList(ProductPromotionSaveDTO productPromotionSaveDTO) {
        return List.of();
    }

    /**
     * 根据关联ID查询单条绑定详情
     * */
    @Override
    public ProductPromotion selectId(Long id) {
        return null;
    }

    /**
     * 根据SKU ID查询所属活动绑定信息
     * */
    @Override
    public List<ProductPromotion> selectSkuList(ProductPromotionSaveDTO productPromotionSaveDTO) {
        return List.of();
    }

    /**
     * 绑定SKU至活动
     * */
    @Override
    public void addPromotion(ProductPromotionSaveDTO productPromotionSaveDTO) {

    }

    /**
     * 解绑SKU（物理删除）
     * */
    @Override
    public void deletePromotion(ProductPromotionSaveDTO productPromotionSaveDTO) {

    }
}
