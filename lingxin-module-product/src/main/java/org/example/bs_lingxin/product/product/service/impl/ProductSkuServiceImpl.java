package org.example.bs_lingxin.product.product.service.impl;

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
@Service
public class ProductSkuServiceImpl implements ProductSkuService {

    private final ProductSkuMapper productSkuMapper;

    public ProductSkuServiceImpl(ProductSkuMapper productSkuMapper) {
        this.productSkuMapper = productSkuMapper;
    }

    private LambdaQueryWrapper<ProductSku> ProductSkuPage(ProductSkuPageQueryDTO productSkuPageQueryDTO) {
        return Wrappers.lambdaQuery(ProductSku.class)
                .eq(productSkuPageQueryDTO.getProductId() != null, ProductSku::getProductId, productSkuPageQueryDTO.getProductId())
                .eq(StringUtils.hasText(productSkuPageQueryDTO.getSkuCode()), ProductSku::getSkuCode, productSkuPageQueryDTO.getSkuCode())
                .eq(productSkuPageQueryDTO.getStatus() != null, ProductSku::getStatus, productSkuPageQueryDTO.getStatus())
                .eq(productSkuPageQueryDTO.getIsPromotion() != null, ProductSku::getIsPromotion, productSkuPageQueryDTO.getIsPromotion())
                .ge(productSkuPageQueryDTO.getPriceMin() != null, ProductSku::getPrice, productSkuPageQueryDTO.getPriceMin())
                .le(productSkuPageQueryDTO.getPriceMax() != null, ProductSku::getPrice, productSkuPageQueryDTO.getPriceMax())
                .ge(productSkuPageQueryDTO.getStockMin() != null, ProductSku::getStock, productSkuPageQueryDTO.getStockMin())
                .le(productSkuPageQueryDTO.getStockMax() != null, ProductSku::getStock, productSkuPageQueryDTO.getStockMax())
                .ge(productSkuPageQueryDTO.getProductionDateStart() != null, ProductSku::getProductionDate, productSkuPageQueryDTO.getProductionDateStart())
                .le(productSkuPageQueryDTO.getProductionDateEnd() != null, ProductSku::getProductionDate, productSkuPageQueryDTO.getProductionDateEnd())
                .ge(productSkuPageQueryDTO.getExpirationDateStart() != null, ProductSku::getExpirationDate, productSkuPageQueryDTO.getExpirationDateStart())
                .le(productSkuPageQueryDTO.getExpirationDateEnd() != null, ProductSku::getExpirationDate, productSkuPageQueryDTO.getExpirationDateEnd())
                .ge(productSkuPageQueryDTO.getCreateTimeStart() != null, ProductSku::getCreateTime, productSkuPageQueryDTO.getCreateTimeStart())
                .le(productSkuPageQueryDTO.getCreateTimeEnd() != null, ProductSku::getCreateTime, productSkuPageQueryDTO.getCreateTimeEnd())
                .orderByDesc(ProductSku::getCreateTime);
    }

    /**
     * SKU分页查询
     * */
    @Override
    public List<ProductSku> selectPageSku(ProductSkuPageQueryDTO productSkuPageQueryDTO) {
        ProductSkuPage(productSkuPageQueryDTO);
        Page<ProductSku> page = new Page<>(productSkuPageQueryDTO.getCurrent(),productSkuPageQueryDTO.getSize());
        Page<ProductSku> productSkuPage = productSkuMapper.selectPage(page, ProductSkuPage(productSkuPageQueryDTO));
        if (productSkuPage.getRecords() == null || productSkuPage.getRecords().isEmpty()){
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return productSkuPage.getRecords();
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
     * 根据SPU商品ID查询全部SKU
     * */
    @Override
    public List<ProductSku> selectProductId(ProductSkuPageQueryDTO productSkuPageQueryDTO) {
        List<ProductSku> productSkus = productSkuMapper.selectList(ProductSkuPage(productSkuPageQueryDTO));
        if (productSkus == null || productSkus.isEmpty()){
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return productSkus;
    }

    /**
     * 	新增SKU规格
     * */
    @Override
    public void addSku(ProductSkuSaveDTO productSkuSaveDTO) {
        ProductSku productSku = new ProductSku();
        BeanUtils.copyProperties(productSkuSaveDTO,productSku);
        int insert = productSkuMapper.insert(productSku);
        if (insert <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 	修改SKU规格
     * */
    @Override
    public void updateSku(ProductSkuSaveDTO productSkuSaveDTO) {
        ProductSku productSku = new ProductSku();
        BeanUtils.copyProperties(productSkuSaveDTO,productSku);
        int insert = productSkuMapper.updateById(productSku);
        if (insert <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 逻辑删除SKU
     * */
    @Override
    public void delectSku(ProductSkuSaveDTO productSkuSaveDTO) {
        ProductSku productSku = new ProductSku();
        BeanUtils.copyProperties(productSkuSaveDTO,productSku);
        int insert = productSkuMapper.deleteById(productSku);
        if (insert <=0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
