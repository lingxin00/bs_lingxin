package org.example.bs_lingxin.trade.cart.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import org.example.bs_lingxin.common.enums.ResultCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.cart.dto.CartAddDTO;
import org.example.bs_lingxin.trade.cart.dto.CartUpdateDTO;
import org.example.bs_lingxin.trade.cart.entity.Cart;
import org.example.bs_lingxin.trade.cart.mapper.CartMapper;
import org.example.bs_lingxin.trade.cart.service.CartService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/** 购物车业务实现：查询、添加、修改、勾选与删除 */
@Service
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;

    public CartServiceImpl(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    /**
     * 查询我的购物车：userId 强制取当前登录用户，空车返回空列表
     * */
    @Override
    public List<Cart> selectList(Long userId) {
        Long loginUserId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Cart> wrapper = Wrappers.lambdaQuery(Cart.class)
                .eq(Cart::getUserId, loginUserId)
                .orderByDesc(Cart::getCreateTime);
        List<Cart> carts = cartMapper.selectList(wrapper);
        return carts == null ? List.of() : carts;
    }

    /**
     * 添加购物车：userId 强制取当前登录用户
     * */
    @Override
    public void addCart(CartAddDTO cartAddDTO) {
        Cart cart = new Cart();
        BeanUtils.copyProperties(cartAddDTO, cart);
        cart.setId(null);
        cart.setUserId(StpUtil.getLoginIdAsLong());
        int insert = cartMapper.insert(cart);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 全选/取消全选购物车
     * */
    @Override
    public void checkAll(Integer selected, Long userId) {
        Cart cart = new Cart();
        cart.setSelected(selected);
        LambdaUpdateWrapper<Cart> updateWrapper = Wrappers.lambdaUpdate(Cart.class)
                .eq(Cart::getUserId, userId);
        cartMapper.update(cart, updateWrapper);
    }

    /**
     * 	修改购物车项(数量、选中状态)，只能修改自己的购物车项
     * */
    @Override
    public void updateCart(Long id, CartUpdateDTO cartUpdateDTO) {
        Cart existing = requireOwned(id);
        Cart cart = new Cart();
        cart.setId(existing.getId());
        cart.setQuantity(cartUpdateDTO.getQuantity());
        cart.setSelected(cartUpdateDTO.getSelected());
        int rows = cartMapper.updateById(cart);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 物理删除购物车项，只能删除自己的购物车项
     * */
    @Override
    public void deleteCart(Long id) {
        Cart existing = requireOwned(id);
        int i = cartMapper.deleteById(existing.getId());
        if (i <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }

    /**
     * 清空已选中购物车项，没有已选项时视为成功
     * */
    @Override
    public void deleteAllCart(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = Wrappers.lambdaQuery(Cart.class)
                .eq(Cart::getUserId, userId)
                .eq(Cart::getSelected, 1);
        cartMapper.delete(wrapper);
    }

    /**
     * 校验购物车项存在且属于当前登录用户
     */
    private Cart requireOwned(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_REQUIRED);
        }
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !Objects.equals(cart.getUserId(), StpUtil.getLoginIdAsLong())) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        return cart;
    }
}
