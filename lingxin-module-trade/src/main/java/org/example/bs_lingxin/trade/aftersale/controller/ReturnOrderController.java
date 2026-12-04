package org.example.bs_lingxin.trade.aftersale.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderAuditDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderCreateDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderPageQueryDTO;
import org.example.bs_lingxin.trade.aftersale.entity.ReturnOrder;
import org.example.bs_lingxin.trade.aftersale.service.ReturnOrderService;
import org.example.bs_lingxin.trade.aftersale.vo.ReturnOrderVO;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/return‑order")
public class ReturnOrderController {

    private final ReturnOrderService returnOrderService;

    public ReturnOrderController(ReturnOrderService returnOrderService) {
        this.returnOrderService = returnOrderService;
    }

    @PostMapping("/create")
    public Result<?> createReturnOrder(@Valid @RequestParam ReturnOrderCreateDTO returnOrderCreateDTO){
        returnOrderService.createReturnOrder(returnOrderCreateDTO);
        return Result.success();
    }

    @GetMapping("/my-page")
    public Result<?> myPage(@Valid @RequestParam ReturnOrderPageQueryDTO returnOrderPageQueryDTO){
        List<ReturnOrder> returnOrders = returnOrderService.returnOrderPage(returnOrderPageQueryDTO);
        return Result.success(returnOrders.stream().map(ReturnOrderVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> selectId(@PathVariable @Valid Long id){
        ReturnOrder returnOrder = returnOrderService.selectId(id);
        return Result.success(new ReturnOrderVO(returnOrder));
    }

    @PostMapping("/{id}/audit")
    public Result<?> audit(@PathVariable @Valid Long id,@Valid @RequestParam ReturnOrderAuditDTO returnOrderAuditDTO){
        returnOrderService.ReturnOrderSelectId(id,returnOrderAuditDTO);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<?> selectPage(@Valid @RequestParam ReturnOrderPageQueryDTO returnOrderPageQueryDTO){
        List<ReturnOrder> returnOrders = returnOrderService.returnOrderPageAdmin(returnOrderPageQueryDTO);
        return Result.success(returnOrders.stream().map(ReturnOrderVO::new).collect(Collectors.toList()));
    }

    @PostMapping("/{id}/receive‑goods")
    public Result<?> returnOrderMerchant(@PathVariable @Valid Long id){
        returnOrderService.returnOrderMerchant(id);
        return Result.success();
    }
}
