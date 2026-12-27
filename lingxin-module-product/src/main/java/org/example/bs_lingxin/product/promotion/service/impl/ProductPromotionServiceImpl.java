package org.example.bs_lingxin.product.promotion.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.promotion.dto.ProductPromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.ProductPromotion;
import org.example.bs_lingxin.product.promotion.mapper.ProductPromotionMapper;
import org.example.bs_lingxin.product.promotion.service.ProductPromotionService;

import java.util.List;
import org.springframework.stereotype.Service;

/** 活动商品关联业务实现：SKU 与促销活动的绑定查询、新增与解绑 */
@Service
public class ProductPromotionServiceImpl implements ProductPromotionService {

    private final ProductPromotionMapper productPromotionMapper;

    public ProductPromotionServiceImpl(ProductPromotionMapper productPromotionMapper) {
        this.productPromotionMapper = productPromotionMapper;
    }

    /**
     * 获取活动绑定的SKU列表，没有时返回空列表
     * */
    @Override
    public List<ProductPromotion> selectList(Long promotionId) {
        return productPromotionMapper.selectList(
                Wrappers.lambdaQuery(ProductPromotion.class)
                        .eq(promotionId != null, ProductPromotion::getPromotionId, promotionId));
    }

    /**
     * 根据关联ID查询单条绑定详情
     * */
    @Override
    public ProductPromotion selectId(Long id) {
        ProductPromotion productPromotion = productPromotionMapper.selectById(id);
        if (productPromotion == null) {
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return productPromotion;
    }

    /**
     * 根据SKU ID查询所属活动绑定信息
     * */
    @Override
    public List<ProductPromotion> selectSkuList(Long skuId) {
        return productPromotionMapper.selectList(
                Wrappers.lambdaQuery(ProductPromotion.class)
                        .eq(skuId != null, ProductPromotion::getSkuId, skuId));
    }

    /**
     * 绑定SKU至活动
     * */
    @Override
    public void addPromotion(ProductPromotionSaveDTO productPromotionSaveDTO) {
        ProductPromotion productPromotion = productPromotionSaveDTO.toEntity();
        productPromotion.setId(null);
        if (productPromotionMapper.insert(productPromotion) <= 0) {
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 解绑SKU（物理删除）
     * */
    @Override
    public void deletePromotion(Long id) {
        if (productPromotionMapper.deleteById(id) <= 0) {
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
