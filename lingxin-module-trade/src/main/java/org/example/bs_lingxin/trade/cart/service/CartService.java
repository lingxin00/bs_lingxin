package org.example.bs_lingxin.trade.cart.service;


import org.example.bs_lingxin.trade.cart.dto.CartAddDTO;
import org.example.bs_lingxin.trade.cart.dto.CartUpdateDTO;
import org.example.bs_lingxin.trade.cart.entity.Cart;

import java.util.List;

public interface CartService {

    List<Cart> selectList(Long id);

    void addCart(CartAddDTO cartAddDTO);

    void updateCart(Long id, CartUpdateDTO cartUpdateDTO);

    void checkAll(Integer selected,Long id);

    void deleteCart(Long id);

    void deleteAllCart(Long id);
}
