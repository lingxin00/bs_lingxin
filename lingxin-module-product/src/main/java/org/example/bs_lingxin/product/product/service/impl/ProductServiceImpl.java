package org.example.bs_lingxin.product.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;
import org.example.bs_lingxin.product.product.mapper.ProductMapper;
import org.example.bs_lingxin.product.product.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    /**
     * 分页查询商品SPU
     * */
    @Override
    public IPage<Product> selectPage(ProductPageQueryDTO productPageQueryDTO) {
        final long MAX_ALLOW_PAGE = 50;
        long current = productPageQueryDTO.getCurrent() == null ? 1L : productPageQueryDTO.getCurrent();
        if (current > MAX_ALLOW_PAGE){
            throw new BusinessException("查询页码不能超过" + MAX_ALLOW_PAGE + "页，请增加筛选条件缩小数据集");
        }
        Product product = new Product();
        BeanUtils.copyProperties(productPageQueryDTO,product);
        LambdaQueryWrapper<Product> wrapper = Wrappers.lambdaQuery(Product.class)
                .eq(product.getId() != null, Product::getId, product.getId())
                .eq(product.getProductCode() != null, Product::getProductCode,product.getProductCode())
                .eq(product.getCategoryId() != null,Product::getCategoryId,product.getCategoryId())
                .eq(product.getMerchantId() != null,Product::getMerchantId,product.getMerchantId())
                .eq(product.getStatus() != null, Product::getStatus,product.getStatus())
                .like(StringUtils.hasText(product.getProductName()),Product::getProductName,product.getProductName())
                .like(StringUtils.hasText(product.getBrand()),Product::getBrand,product.getBrand())
                .like(StringUtils.hasText(product.getDescription()),Product::getDescription,product.getDescription());
        Page<Product> page = new Page<>(current,productPageQueryDTO.getSize());
        Page<Product> result = productMapper.selectPage(page, wrapper);
        if (result.getRecords().isEmpty()){
            throw new BusinessException("暂无数据");
        }
        return result;
    }

    @Override
    public Product selecrId(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null){
            throw new BusinessException("该商品不存在");
        }
        return product;
    }

    @Override
    public void productAdd(ProductSaveDTO productSaveDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productSaveDTO,product);
        int insert = productMapper.insert(product);
        if (insert < 1){
            throw new BusinessException("新增商品失败");
        }
    }

    @Override
    public void productUpdate(ProductSaveDTO productSaveDTO) {
        selecrId(productSaveDTO.getId());
        Product product = new Product();
        BeanUtils.copyProperties(productSaveDTO,product);
        int i = productMapper.updateById(product);
        if (i == 0){
            throw new BusinessException("修改商品失败");
        }
    }

    @Override
    public void productDelect(Long id) {
        selecrId(id);
        int i = productMapper.deleteById(id);
        if (i == 0){
            throw new BusinessException("商品删除失败");
        }
    }
}
