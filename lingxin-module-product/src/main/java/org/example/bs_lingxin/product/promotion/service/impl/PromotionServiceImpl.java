package org.example.bs_lingxin.product.promotion.service.impl;

import org.example.bs_lingxin.common.enums.ResultCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;
import org.example.bs_lingxin.product.promotion.mapper.PromotionMapper;
import org.example.bs_lingxin.product.promotion.service.PromotionService;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.util.List;

public class PromotionServiceImpl implements PromotionService {

    private final PromotionMapper promotionMapper;

    public PromotionServiceImpl(PromotionMapper promotionMapper) {
        this.promotionMapper = promotionMapper;
    }

    /**
     * 活动分页查询
     * */
    @Override
    public List<Promotion> selectPage(PromotionPageQueryDTO promotionPageQueryDTO) {
        LambdaQueryWrapper<Promotion> wrapper = Wrappers.lambdaQuery(Promotion.class)
                .eq(promotionPageQueryDTO.getId() != null,Promotion::getId,promotionPageQueryDTO.getId())
                .eq(StringUtils.hasText(promotionPageQueryDTO.getPromotionName()),Promotion::getPromotionName,promotionPageQueryDTO.getPromotionName())
                .eq(StringUtils.hasText(promotionPageQueryDTO.getPromotionCode()),Promotion::getPromotionCode,promotionPageQueryDTO.getPromotionCode())
                .eq(promotionPageQueryDTO.getPromotionType() != null,Promotion::getPromotionType,promotionPageQueryDTO.getPromotionType())
                .eq(promotionPageQueryDTO.getStatus() !=null,Promotion::getStatus,promotionPageQueryDTO.getStatus())
                .ge(promotionPageQueryDTO.getStartTimeStart() !=null,Promotion::getCreateTime,promotionPageQueryDTO.getStartTimeStart())
                .le(promotionPageQueryDTO.getStartTimeEnd() !=null,Promotion::getCreateTime,promotionPageQueryDTO.getStartTimeEnd())
                .ge(promotionPageQueryDTO.getEndTimeStart() != null,Promotion::getEndTime,promotionPageQueryDTO.getEndTimeStart())
                .le(promotionPageQueryDTO.getEndTimeEnd() != null,Promotion::getEndTime,promotionPageQueryDTO.getEndTimeEnd())
                .orderByDesc(Promotion::getCreateTime);
        Page<Promotion> page = new Page<>(promotionPageQueryDTO.getCurrent(),promotionPageQueryDTO.getSize());
        Page page1 = promotionMapper.selectPage(page, wrapper);
        if (page1.getRecords() == null || page1.getRecords().isEmpty()){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return page1.getRecords();
    }

    /**
     * 根据ID查询活动详情
     * */
    @Override
    public Promotion selectId(PromotionPageQueryDTO promotionPageQueryDTO) {
        Promotion promotion = promotionMapper.selectById(promotionPageQueryDTO.getId());
        if (promotion == null){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return promotion;
    }

    /**
     * 查询当前正在生效的活动列表
     *
     */
    @Override
    public List<Promotion> selectPromotion(PromotionPageQueryDTO promotionPageQueryDTO) {
        LambdaQueryWrapper<Promotion> wrapper =Wrappers.lambdaQuery(Promotion.class)
                        .eq(promotionPageQueryDTO.getStatus() == 1,Promotion::getStatus,promotionPageQueryDTO.getStatus());
        List<Promotion> list = promotionMapper.selectList(wrapper);
        if (list ==null || list.isEmpty()){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return list;
    }

    /**
     * 创建促销活动
     * */
    @Override
    public void addPromotion(PromotionSaveDTO promotionSaveDTO) {
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(promotionSaveDTO,promotion);
        int insert = promotionMapper.insert(promotion);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 修改促销活动
     * */
    @Override
    public void updatePromotion(PromotionSaveDTO promotionSaveDTO) {
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(promotionSaveDTO,promotion);
        int insert = promotionMapper.updateById(promotion);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 逻辑删除促销活动
     * */
    @Override
    public void deletePromotion(Long id) {
        int insert = promotionMapper.deleteById(id);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
