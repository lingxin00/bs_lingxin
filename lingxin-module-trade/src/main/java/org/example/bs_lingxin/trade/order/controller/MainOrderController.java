package org.example.bs_lingxin.trade.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.order.dto.OrderCreateDTO;
import org.example.bs_lingxin.trade.order.dto.OrderPageQueryDTO;
import org.example.bs_lingxin.trade.order.service.MainOrderService;
import org.example.bs_lingxin.trade.order.vo.MainOrderVO;
import org.springframework.web.bind.annotation.*;

/** 主订单接口：创建订单、订单分页、详情及取消 */
@Slf4j
@RestController
@RequestMapping("/api/main-order")
public class MainOrderController {

    private final MainOrderService mainOrderService;

    public MainOrderController(MainOrderService mainOrderService) {
        this.mainOrderService = mainOrderService;
    }

    /** 创建订单 */
    @PostMapping("/create")
    public Result<Void> create(@Valid @RequestBody OrderCreateDTO orderCreateDTO){
        mainOrderService.createOrder(orderCreateDTO);
        return Result.success();
    }

    /** 分页查询当前用户的订单 */
    @GetMapping("/my-page")
    public Result<PageResult<MainOrderVO>> selectPage(@Valid @ModelAttribute OrderPageQueryDTO orderPageQueryDTO){
        return Result.success(mainOrderService.selectPageOrder(orderPageQueryDTO).map(MainOrderVO::new));
    }

    /** 按 ID 查询订单详情 */
    @GetMapping("/{id}")
    public Result<MainOrderVO> selectId(@PathVariable Long id){
        return Result.success(new MainOrderVO(mainOrderService.selectId(id)));
    }

    /** 取消未支付订单 */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id){
        mainOrderService.deleteOrder(id);
        return Result.success();
    }

}
