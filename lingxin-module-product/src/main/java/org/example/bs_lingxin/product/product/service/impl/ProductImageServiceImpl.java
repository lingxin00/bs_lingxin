package org.example.bs_lingxin.product.product.service.impl;

import org.example.bs_lingxin.common.enums.ResultCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.product.dto.ProductImageSaveDTO;
import org.example.bs_lingxin.product.product.entity.ProductImage;
import org.example.bs_lingxin.product.product.mapper.ProductImageMapper;
import org.example.bs_lingxin.product.product.service.ProductImageService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageMapper productImageMapper;

    public ProductImageServiceImpl(ProductImageMapper productImageMapper) {
        this.productImageMapper = productImageMapper;
    }

    /**
     * 根据SPU商品ID查询图片列表
     * */
    @Override
    public List<ProductImage> selectSpuId(Long productId) {
        List<ProductImage> productImages = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, productId));
        if (productImages == null || productImages.isEmpty()){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return productImages;
    }

    /**
     *	根据ID查询单张图片详情
     * */
    @Override
    public ProductImage selectId(Long id) {
        ProductImage productImage = productImageMapper.selectById(id);
        if (productImage == null){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return productImage;
    }

    /**
     *	新增商品图片
     * */
    @Override
    public void addImage(ProductImageSaveDTO productImageSaveDTO) {
        ProductImage productImage = ProductImagecopy(productImageSaveDTO);
        int insert = productImageMapper.insert(productImage);
        if (insert <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 修改图片
     * */
    @Override
    public void updateImage(ProductImageSaveDTO productImageSaveDTO) {
        ProductImage productImage = ProductImagecopy(productImageSaveDTO);
        int i = productImageMapper.updateById(productImage);
        if (i <=0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     *删除单张图片
     * */
    @Override
    public void delectImage(Long id) {
        int i = productImageMapper.deleteById(id);
        if (i <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }

    /**
     *  将DTO转为实体类
     * */
    private ProductImage ProductImagecopy(ProductImageSaveDTO productImageSaveDTO){
        ProductImage productImage = new ProductImage();
        BeanUtils.copyProperties(productImageSaveDTO,productImage);
        return productImage;
    }
}
