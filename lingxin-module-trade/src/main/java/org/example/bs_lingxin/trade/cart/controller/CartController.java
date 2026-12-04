package org.example.bs_lingxin.trade.cart.controller;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.cart.dto.CartAddDTO;
import org.example.bs_lingxin.trade.cart.dto.CartUpdateDTO;
import org.example.bs_lingxin.trade.cart.entity.Cart;
import org.example.bs_lingxin.trade.cart.service.CartService;
import org.example.bs_lingxin.trade.cart.vo.CartVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/list")
    public Result<?> selectList(){
        Long userId = StpUtil.getLoginIdAsLong();
        List<Cart> carts = cartService.selectList(userId);
        return Result.success(carts.stream().map(CartVO::new).collect(Collectors.toList()));
    }

    @PostMapping("/add")
    public Result<?> addCart(@Valid @RequestParam CartAddDTO cartAddDTO){
        cartService.addCart(cartAddDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> updateCart(@Valid Long id, @Valid @RequestParam CartUpdateDTO cartUpdateDTO){
        cartService.updateCart(id,cartUpdateDTO);
        return Result.success();
    }

    @PutMapping("/checkAll")
    public Result<?> checkAllCart(Integer selected,Long id){
        cartService.checkAll(selected,id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteId(@Valid @PathVariable Long id){
        cartService.deleteCart(id);
        return Result.success();
    }

    @DeleteMapping("/clearSelected")
    public Result<?> deleteAll(){
        Long userId = StpUtil.getLoginIdAsLong();
        cartService.deleteAllCart(userId);
        return Result.success();
    }
}
