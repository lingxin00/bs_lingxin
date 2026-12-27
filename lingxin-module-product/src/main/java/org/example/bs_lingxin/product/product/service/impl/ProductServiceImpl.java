package org.example.bs_lingxin.product.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.product.dto.ProductPageQueryDTO;
import org.example.bs_lingxin.product.product.dto.ProductSaveDTO;
import org.example.bs_lingxin.product.product.entity.Product;
import org.example.bs_lingxin.product.product.mapper.ProductMapper;
import org.example.bs_lingxin.product.product.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 商品 SPU 业务实现：商品分页、详情与增删改 */
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private static final String PRODUCT_KEY = "product:detail:";
    private final RedisTemplate<String,Object> redisTemplate;

    public ProductServiceImpl(ProductMapper productMapper,RedisTemplate<String,Object> redisTemplate) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 分页查询商品SPU
     * */
    @Override
    public PageResult<Product> selectPage(ProductPageQueryDTO productPageQueryDTO) {
        // 限制最大跳转页码50页
        final long MAX_ALLOW_PAGE = 50;
        long current = productPageQueryDTO.getCurrent() == null ? 1L : productPageQueryDTO.getCurrent();
        if (current > MAX_ALLOW_PAGE){
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        long size = productPageQueryDTO.getSize() == null ? 10L : productPageQueryDTO.getSize();
        LambdaQueryWrapper<Product> wrapper = Wrappers.lambdaQuery(Product.class)
                .eq(productPageQueryDTO.getId() != null, Product::getId, productPageQueryDTO.getId())
                .eq(StringUtils.hasText(productPageQueryDTO.getProductCode()), Product::getProductCode, productPageQueryDTO.getProductCode())
                .eq(productPageQueryDTO.getCategoryId() != null,Product::getCategoryId,productPageQueryDTO.getCategoryId())
                .eq(productPageQueryDTO.getMerchantId() != null,Product::getMerchantId,productPageQueryDTO.getMerchantId())
                .eq(productPageQueryDTO.getStatus() != null, Product::getStatus,productPageQueryDTO.getStatus())
                .like(StringUtils.hasText(productPageQueryDTO.getProductName()),Product::getProductName,productPageQueryDTO.getProductName())
                .like(StringUtils.hasText(productPageQueryDTO.getBrand()),Product::getBrand,productPageQueryDTO.getBrand())
                .like(StringUtils.hasText(productPageQueryDTO.getDescription()),Product::getDescription,productPageQueryDTO.getDescription());
        Page<Product> page = new Page<>(current,size);
        IPage<Product> pageResult = productMapper.selectPage(page, wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), current, size);
    }

    /** 按 ID 查询商品详情 */
    @Override
    public Product selectId(Long id) {
        String key = PRODUCT_KEY + id;
        Object value = redisTemplate.opsForValue().get(key);
        if(value instanceof Product product){
            return product;
        }
        Product product = productMapper.selectById(id);
        if (product == null){
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        redisTemplate.opsForValue().set(key, product,
                1 + ThreadLocalRandom.current().nextInt(1,21), TimeUnit.MINUTES);
        return product;
    }

    /** 新增商品 */
    @Override
    public void productAdd(ProductSaveDTO productSaveDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productSaveDTO,product);
        product.setId(null);
        if (productMapper.insert(product) < 1){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /** 修改商品 */
    @Override
    public void productUpdate(Long id, ProductSaveDTO productSaveDTO) {
        selectId(id);
        Product product = new Product();
        BeanUtils.copyProperties(productSaveDTO,product);
        product.setId(id);
        if (productMapper.updateById(product) == 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
        // 写操作后删除详情缓存，下次读取回源，避免把 DTO 中未传字段的 null 覆盖进缓存
        redisTemplate.delete(PRODUCT_KEY + id);
    }

    /** 逻辑删除商品 */
    @Override
    public void productDelect(Long id) {
        selectId(id);
        if (productMapper.deleteById(id) == 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
        redisTemplate.delete(PRODUCT_KEY + id);
    }
}
