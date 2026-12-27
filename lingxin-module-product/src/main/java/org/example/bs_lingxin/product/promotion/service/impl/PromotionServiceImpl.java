package org.example.bs_lingxin.product.promotion.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.promotion.dto.PromotionPageQueryDTO;
import org.example.bs_lingxin.product.promotion.dto.PromotionSaveDTO;
import org.example.bs_lingxin.product.promotion.entity.Promotion;
import org.example.bs_lingxin.product.promotion.mapper.PromotionMapper;
import org.example.bs_lingxin.product.promotion.service.PromotionService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 促销活动业务实现：活动分页、详情与增删改 */
@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionMapper promotionMapper;
    private final RedisTemplate<String,Object> redisTemplate;
    private static final String PROMOTION_KEY = "promotion:";
    private static final String VALID_KEY = "promotion:valid";

    public PromotionServiceImpl(PromotionMapper promotionMapper,RedisTemplate<String,Object> redisTemplate) {
        this.promotionMapper = promotionMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 活动分页查询
     * */
    @Override
    public PageResult<Promotion> selectPage(PromotionPageQueryDTO dto) {
        long current = dto.getCurrent() == null ? 1L : dto.getCurrent();
        long size = dto.getSize() == null ? 10L : dto.getSize();
        LambdaQueryWrapper<Promotion> wrapper = Wrappers.lambdaQuery(Promotion.class)
                .eq(dto.getId() != null,Promotion::getId,dto.getId())
                .eq(StringUtils.hasText(dto.getPromotionName()),Promotion::getPromotionName,dto.getPromotionName())
                .eq(StringUtils.hasText(dto.getPromotionCode()),Promotion::getPromotionCode,dto.getPromotionCode())
                .eq(dto.getPromotionType() != null,Promotion::getPromotionType,dto.getPromotionType())
                .eq(dto.getStatus() != null,Promotion::getStatus,dto.getStatus())
                .ge(dto.getStartTimeStart() != null,Promotion::getStartTime,dto.getStartTimeStart())
                .le(dto.getStartTimeEnd() != null,Promotion::getStartTime,dto.getStartTimeEnd())
                .ge(dto.getEndTimeStart() != null,Promotion::getEndTime,dto.getEndTimeStart())
                .le(dto.getEndTimeEnd() != null,Promotion::getEndTime,dto.getEndTimeEnd())
                .orderByDesc(Promotion::getCreateTime);
        Page<Promotion> page = new Page<>(current, size);
        Page<Promotion> result = promotionMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), current, size);
    }

    /**
     * 根据ID查询活动详情
     * */
    @Override
    public Promotion selectId(Long id) {
        String key = PROMOTION_KEY + id;
        Object value = redisTemplate.opsForValue().get(key);
        if(value instanceof Promotion promotion){
            return promotion;
        }
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        redisTemplate.opsForValue().set(key, promotion,
                1 + ThreadLocalRandom.current().nextInt(1,21), TimeUnit.MINUTES);
        return promotion;
    }

    /**
     * 查询当前正在生效的活动列表（进行中且处于活动时间范围内），没有时返回空列表
     */
    @Override
    public List<Promotion> selectPromotion() {
        Object cached = redisTemplate.opsForValue().get(VALID_KEY);
        if (cached instanceof List<?> list) {
            return list.stream()
                    .filter(Promotion.class::isInstance)
                    .map(Promotion.class::cast)
                    .toList();
        }
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Promotion> wrapper = Wrappers.lambdaQuery(Promotion.class)
                .eq(Promotion::getStatus, 1)
                .le(Promotion::getStartTime, now)
                .ge(Promotion::getEndTime, now)
                .orderByDesc(Promotion::getCreateTime);
        List<Promotion> list = promotionMapper.selectList(wrapper);
        if (list.isEmpty()) {
            return List.of();
        }
        redisTemplate.opsForValue().set(VALID_KEY, list,
                1 + ThreadLocalRandom.current().nextInt(1,21), TimeUnit.MINUTES);
        return list;
    }

    /**
     * 创建促销活动
     * */
    @Override
    public void addPromotion(PromotionSaveDTO promotionSaveDTO) {
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(promotionSaveDTO,promotion);
        promotion.setId(null);
        if (promotionMapper.insert(promotion) <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
        redisTemplate.delete(VALID_KEY);
    }

    /**
     * 修改促销活动：写操作后删除相关缓存，下次读取回源
     * */
    @Override
    public void updatePromotion(Long id, PromotionSaveDTO promotionSaveDTO) {
        selectId(id);
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(promotionSaveDTO,promotion);
        promotion.setId(id);
        if (promotionMapper.updateById(promotion) <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
        redisTemplate.delete(PROMOTION_KEY + id);
        redisTemplate.delete(VALID_KEY);
    }

    /**
     * 逻辑删除促销活动
     * */
    @Override
    public void deletePromotion(Long id) {
        if (promotionMapper.deleteById(id) <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
        redisTemplate.delete(PROMOTION_KEY + id);
        redisTemplate.delete(VALID_KEY);
    }
}
