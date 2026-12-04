package org.example.bs_lingxin.trade.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.order.dto.OrderCreateDTO;
import org.example.bs_lingxin.trade.order.dto.OrderPageQueryDTO;
import org.example.bs_lingxin.trade.order.entity.MainOrder;
import org.example.bs_lingxin.trade.order.service.MainOrderService;
import org.example.bs_lingxin.trade.order.vo.MainOrderVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/main‑order")
public class MainOrderController {

    private final MainOrderService mainOrderService;

    public MainOrderController(MainOrderService mainOrderService) {
        this.mainOrderService = mainOrderService;
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestParam OrderCreateDTO orderCreateDTO){
        mainOrderService.createOrder(orderCreateDTO);
        return Result.success();
    }

    @GetMapping("/my-page")
    public  Result<?> selectPage(@Valid @RequestParam OrderPageQueryDTO orderPageQueryDTO){
        List<MainOrder> mainOrders = mainOrderService.selectPageOrder(orderPageQueryDTO);
        return Result.success(mainOrders.stream().map(MainOrderVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> selectId(@PathVariable @Valid Long id){
        MainOrder mainOrder = mainOrderService.selectId(id);
        return Result.success(new MainOrderVO(mainOrder));
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable @Valid Long id){
        mainOrderService.deleteOrder(id);
        return Result.success();
    }

}
