package org.example.bs_lingxin.trade.order.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.member.user.entity.UserAddress;
import org.example.bs_lingxin.member.user.mapper.UserAddressMapper;
import org.example.bs_lingxin.product.product.entity.Product;
import org.example.bs_lingxin.product.product.entity.ProductSku;
import org.example.bs_lingxin.product.product.mapper.ProductMapper;
import org.example.bs_lingxin.product.product.mapper.ProductSkuMapper;
import org.example.bs_lingxin.trade.cart.entity.Cart;
import org.example.bs_lingxin.trade.cart.mapper.CartMapper;
import org.example.bs_lingxin.trade.order.dto.OrderCreateDTO;
import org.example.bs_lingxin.trade.order.dto.OrderPageQueryDTO;
import org.example.bs_lingxin.trade.order.entity.MainOrder;
import org.example.bs_lingxin.trade.order.entity.OrderItem;
import org.example.bs_lingxin.trade.order.entity.SubOrder;
import org.example.bs_lingxin.trade.order.mapper.MainOrderMapper;
import org.example.bs_lingxin.trade.order.mapper.OrderItemMapper;
import org.example.bs_lingxin.trade.order.mapper.SubOrderMapper;
import org.example.bs_lingxin.trade.order.service.MainOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 主订单业务实现：创建订单、分页、详情与取消 */
@Service
public class MainOrderServiceImpl implements MainOrderService {

    private final MainOrderMapper mainOrderMapper;
    private final SubOrderMapper subOrderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductSkuMapper productSkuMapper;
    private final ProductMapper productMapper;
    private final UserAddressMapper userAddressMapper;

    public MainOrderServiceImpl(MainOrderMapper mainOrderMapper,
                                SubOrderMapper subOrderMapper,
                                OrderItemMapper orderItemMapper,
                                CartMapper cartMapper,
                                ProductSkuMapper productSkuMapper,
                                ProductMapper productMapper,
                                UserAddressMapper userAddressMapper) {
        this.mainOrderMapper = mainOrderMapper;
        this.subOrderMapper = subOrderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartMapper = cartMapper;
        this.productSkuMapper = productSkuMapper;
        this.productMapper = productMapper;
        this.userAddressMapper = userAddressMapper;
    }

    /**
     * 取消未支付订单
     * */
    @Override
    public void deleteOrder(Long id) {
        int i = mainOrderMapper.deleteById(id);
        if (i <= 0){
            throw new BusinessException(ResultCode.OPERATION_FAILED);
        }
    }

    /**
     * 	订单详情
     * */
    @Override
    public MainOrder selectId(Long id) {
        MainOrder mainOrder = mainOrderMapper.selectById(id);
        if (mainOrder == null){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return mainOrder;
    }

    /**
     * 我的订单分页
     * */
    @Override
    public PageResult<MainOrder> selectPageOrder(OrderPageQueryDTO orderPageQueryDTO) {
        // "我的订单"：userId 强制从 token 取，不使用前端传参，防止越权查看他人订单
        Long current = orderPageQueryDTO.getCurrent();
        Long size = orderPageQueryDTO.getSize();
        if (current == null || current < 1) {
            throw new BusinessException(ResultCode.PAGE_INVALID);
        }
        if (size == null || size < 1) {
            throw new BusinessException(ResultCode.PAGE_SIZE_INVALID);
        }
        if (current > 50) {
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<MainOrder> wrapper = Wrappers.lambdaQuery(MainOrder.class)
                .eq(MainOrder::getUserId, userId)
                .eq(orderPageQueryDTO.getId() != null, MainOrder::getId, orderPageQueryDTO.getId())
                .eq(StringUtils.hasText(orderPageQueryDTO.getOrderNo()), MainOrder::getOrderNo, orderPageQueryDTO.getOrderNo())
                .eq(orderPageQueryDTO.getOrderStatus() != null, MainOrder::getOrderStatus, orderPageQueryDTO.getOrderStatus())
                .eq(orderPageQueryDTO.getPayStatus() != null, MainOrder::getPayStatus, orderPageQueryDTO.getPayStatus())
                .ge(orderPageQueryDTO.getCreateTimeStart() != null, MainOrder::getCreateTime, orderPageQueryDTO.getCreateTimeStart())
                .le(orderPageQueryDTO.getCreateTimeEnd() != null, MainOrder::getCreateTime, orderPageQueryDTO.getCreateTimeEnd())
                .orderByDesc(MainOrder::getCreateTime);
        Page<MainOrder> page = new Page<>(orderPageQueryDTO.getCurrent(), orderPageQueryDTO.getSize());
        IPage<MainOrder> pageResult = mainOrderMapper.selectPage(page, wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(),
                orderPageQueryDTO.getCurrent(), orderPageQueryDTO.getSize());
    }

    /**
     *  创建订单
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(OrderCreateDTO orderCreateDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        MainOrder mainOrder = new MainOrder();
        mainOrder.setUserId(userId);
        BeanUtils.copyProperties(orderCreateDTO,mainOrder);
        int insert = mainOrderMapper.insert(mainOrder);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 修改订单
     * */
    @Override
    public void updateOrder(OrderCreateDTO orderCreateDTO) {
        Long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<MainOrder> wrapper = Wrappers.lambdaQuery(MainOrder.class)
                .eq(MainOrder::getUserId, userId)
                .eq(orderCreateDTO.getId() != null, MainOrder::getId, orderCreateDTO.getId())
                .eq(StringUtils.hasText(orderCreateDTO.getOrderNo()), MainOrder::getOrderNo, orderCreateDTO.getOrderNo())
                .eq(orderCreateDTO.getOrderStatus() != null, MainOrder::getOrderStatus, orderCreateDTO.getOrderStatus())
                .eq(orderCreateDTO.getPayStatus() != null, MainOrder::getPayStatus, orderCreateDTO.getPayStatus())
                .ge(orderCreateDTO.getCreateTimeStart() != null, MainOrder::getCreateTime, orderCreateDTO.getCreateTimeStart())
                .le(orderCreateDTO.getCreateTimeEnd() != null, MainOrder::getCreateTime, orderCreateDTO.getCreateTimeEnd())
                .orderByDesc(MainOrder::getCreateTime);
        int update = mainOrderMapper.update(wrapper);
        if (update <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }
}
