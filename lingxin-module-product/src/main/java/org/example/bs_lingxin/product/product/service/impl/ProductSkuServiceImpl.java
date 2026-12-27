package org.example.bs_lingxin.product.product.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.product.dto.ProductSkuPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSkuSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductSku;
import org.example.bs_lingxin.product.product.mapper.ProductSkuMapper;
import org.example.bs_lingxin.product.product.service.ProductSkuService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
/** 商品 SKU 业务实现：SKU 分页、详情与增删改 */
@Service
public class ProductSkuServiceImpl implements ProductSkuService {

    private final ProductSkuMapper productSkuMapper;

    public ProductSkuServiceImpl(ProductSkuMapper productSkuMapper) {
        this.productSkuMapper = productSkuMapper;
    }

    private LambdaQueryWrapper<ProductSku> buildQuery(ProductSkuPageQueryDTO dto) {
        return Wrappers.lambdaQuery(ProductSku.class)
                .eq(dto.getProductId() != null, ProductSku::getProductId, dto.getProductId())
                .eq(StringUtils.hasText(dto.getSkuCode()), ProductSku::getSkuCode, dto.getSkuCode())
                .eq(dto.getStatus() != null, ProductSku::getStatus, dto.getStatus())
                .eq(dto.getIsPromotion() != null, ProductSku::getIsPromotion, dto.getIsPromotion())
                .ge(dto.getPriceMin() != null, ProductSku::getPrice, dto.getPriceMin())
                .le(dto.getPriceMax() != null, ProductSku::getPrice, dto.getPriceMax())
                .ge(dto.getStockMin() != null, ProductSku::getStock, dto.getStockMin())
                .le(dto.getStockMax() != null, ProductSku::getStock, dto.getStockMax())
                .ge(dto.getProductionDateStart() != null, ProductSku::getProductionDate, dto.getProductionDateStart())
                .le(dto.getProductionDateEnd() != null, ProductSku::getProductionDate, dto.getProductionDateEnd())
                .ge(dto.getExpirationDateStart() != null, ProductSku::getExpirationDate, dto.getExpirationDateStart())
                .le(dto.getExpirationDateEnd() != null, ProductSku::getExpirationDate, dto.getExpirationDateEnd())
                .ge(dto.getCreateTimeStart() != null, ProductSku::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, ProductSku::getCreateTime, dto.getCreateTimeEnd())
                .orderByDesc(ProductSku::getCreateTime);
    }

    /**
     * SKU分页查询
     * */
    @Override
    public PageResult<ProductSku> selectPageSku(ProductSkuPageQueryDTO productSkuPageQueryDTO) {
        long current = productSkuPageQueryDTO.getCurrent() == null ? 1L : productSkuPageQueryDTO.getCurrent();
        long size = productSkuPageQueryDTO.getSize() == null ? 10L : productSkuPageQueryDTO.getSize();
        Page<ProductSku> page = new Page<>(current, size);
        Page<ProductSku> productSkuPage = productSkuMapper.selectPage(page, buildQuery(productSkuPageQueryDTO));
        return PageResult.of(productSkuPage.getRecords(), productSkuPage.getTotal(), current, size);
    }

    /**
     * 根据ID查询SKU详情
     * */
    @Override
    public ProductSku selectId(Long id) {
        ProductSku productSku = productSkuMapper.selectById(id);
        if (productSku == null){
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return productSku;
    }

    /**
     * 根据SPU商品ID查询全部SKU，没有时返回空列表
     * */
    @Override
    public List<ProductSku> selectProductId(ProductSkuPageQueryDTO productSkuPageQueryDTO) {
        return productSkuMapper.selectList(buildQuery(productSkuPageQueryDTO));
    }

    /**
     * 	新增SKU规格
     * */
    @Override
    public void addSku(ProductSkuSaveDTO productSkuSaveDTO) {
        ProductSku productSku = new ProductSku();
        BeanUtils.copyProperties(productSkuSaveDTO,productSku);
        productSku.setId(null);
        int insert = productSkuMapper.insert(productSku);
        if (insert <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 	修改SKU规格
     * */
    @Override
    public void updateSku(Long id, ProductSkuSaveDTO productSkuSaveDTO) {
        ProductSku productSku = new ProductSku();
        BeanUtils.copyProperties(productSkuSaveDTO,productSku);
        productSku.setId(id);
        int update = productSkuMapper.updateById(productSku);
        if (update <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 逻辑删除SKU
     * */
    @Override
    public void delectSku(Long id) {
        int delete = productSkuMapper.deleteById(id);
        if (delete <=0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
