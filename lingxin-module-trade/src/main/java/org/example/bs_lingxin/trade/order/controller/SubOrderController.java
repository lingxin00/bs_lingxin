package org.example.bs_lingxin.trade.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.order.dto.SubOrderShipDTO;
import org.example.bs_lingxin.trade.order.service.SubOrderService;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/sub-order")
public class SubOrderController {

    private final SubOrderService subOrderService;

    public SubOrderController(SubOrderService subOrderService) {
        this.subOrderService = subOrderService;
    }

    @PostMapping("/{id}/ship")
    public Result<?> ship(@PathVariable @Valid Long id,@Valid @RequestParam SubOrderShipDTO subOrderShipDTO){
        subOrderService.addSub(id,subOrderShipDTO);
        return Result.success();
    }

    @PostMapping("/{id/receive}")
    public Result<?> selectIduser(@PathVariable @Valid Long id){
        subOrderService.selectIdUser(id);
        return Result.success();
    }

    @GetMapping("/{id}/logistics")
    public Result<?> selectId(@PathVariable @Valid Long id){
        subOrderService.selectId(id);
        return Result.success();
    }

}
