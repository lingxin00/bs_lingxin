package org.example.bs_lingxin.trade.cart.service.impl;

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

@Service
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;

    public CartServiceImpl(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    /**
     * 查询我的购物车
     * */
    @Override
    public List<Cart> selectList(Long id) {
        LambdaQueryWrapper<Cart> wrapper = Wrappers.lambdaQuery(Cart.class)
                .eq(Cart::getId,id);
        List<Cart> carts = cartMapper.selectList(wrapper);
        if (carts == null || carts.isEmpty()){
            throw new BusinessException(ResultCode.CART_EMPTY);
        }
        return carts;
    }

    /**
     * 添加购物车
     * */
    @Override
    public void addCart(CartAddDTO cartAddDTO) {
        Cart cart = new Cart();
        BeanUtils.copyProperties(cartAddDTO,cart);
        int insert = cartMapper.insert(cart);
        if (insert <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 全选/取消全选购物车
     * */
    @Override
    public void checkAll(Integer selected, Long id) {
        Cart cart = new Cart();
        cart.setSelected(selected);
        LambdaUpdateWrapper<Cart> updateWrapper = Wrappers.lambdaUpdate(Cart.class)
                .eq(Cart::getUserId, id);
        int update = cartMapper.update(cart, updateWrapper);
        if (update <= 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 	修改购物车项(数量、选中状态)
     * */
    @Override
    public void updateCart(Long id, CartUpdateDTO cartUpdateDTO) {
        Cart cart = new Cart();
        cart.setId(id);
        cart.setQuantity(cartUpdateDTO.getQuantity());
        cart.setSelected(cartUpdateDTO.getSelected());
        int rows = cartMapper.updateById(cart);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 物理删除购物车项
     * */
    @Override
    public void deleteCart(Long id) {
        int i = cartMapper.deleteById(id);
        if (i <= 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }

    /**
     * 清空已选中购物车项
     * */
    @Override
    public void deleteAllCart(Long id) {
        LambdaQueryWrapper<Cart> wrapper = Wrappers.lambdaQuery(Cart.class)
                .eq(Cart::getUserId, id)
                .eq(Cart::getSelected, 1);
        int deleted = cartMapper.delete(wrapper);
        if (deleted <= 0) {
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
