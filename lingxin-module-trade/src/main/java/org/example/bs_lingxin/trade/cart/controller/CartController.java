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

/** 购物车接口：查询、添加、修改、全选与删除购物车项 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** 查询当前用户的购物车列表 */
    @GetMapping("/list")
    public Result<List<CartVO>> selectList(){
        List<Cart> carts = cartService.selectList(StpUtil.getLoginIdAsLong());
        return Result.success(carts.stream().map(CartVO::new).toList());
    }

    /** 添加商品到购物车 */
    @PostMapping("/add")
    public Result<Void> addCart(@Valid @RequestBody CartAddDTO cartAddDTO){
        cartService.addCart(cartAddDTO);
        return Result.success();
    }

    /** 修改购物车项数量与选中状态 */
    @PutMapping("/{id}")
    public Result<Void> updateCart(@PathVariable Long id, @Valid @RequestBody CartUpdateDTO cartUpdateDTO){
        cartService.updateCart(id, cartUpdateDTO);
        return Result.success();
    }

    /** 全选或取消全选当前用户的购物车项 */
    @PutMapping("/checkAll")
    public Result<Void> checkAllCart(@RequestParam Integer selected){
        cartService.checkAll(selected, StpUtil.getLoginIdAsLong());
        return Result.success();
    }

    /** 删除单个购物车项 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteId(@PathVariable Long id){
        cartService.deleteCart(id);
        return Result.success();
    }

    /** 清空已选中的购物车项 */
    @DeleteMapping("/clearSelected")
    public Result<Void> deleteAll(){
        cartService.deleteAllCart(StpUtil.getLoginIdAsLong());
        return Result.success();
    }
}
