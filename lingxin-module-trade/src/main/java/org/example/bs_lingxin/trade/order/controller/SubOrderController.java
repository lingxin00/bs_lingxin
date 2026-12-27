package org.example.bs_lingxin.trade.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.order.dto.SubOrderShipDTO;
import org.example.bs_lingxin.trade.order.service.SubOrderService;
import org.example.bs_lingxin.trade.order.vo.SubOrderVO;
import org.springframework.web.bind.annotation.*;

/** 子订单接口：商家发货、确认收货及物流查询 */
@Slf4j
@RestController
@RequestMapping("/api/sub-order")
public class SubOrderController {

    private final SubOrderService subOrderService;

    public SubOrderController(SubOrderService subOrderService) {
        this.subOrderService = subOrderService;
    }

    /** 商家发货并填写物流信息 */
    @PostMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, @Valid @RequestBody SubOrderShipDTO subOrderShipDTO){
        subOrderService.addSub(id,subOrderShipDTO);
        return Result.success();
    }

    /** 用户确认收货 */
    @PostMapping("/{id}/receive")
    public Result<Void> selectIduser(@PathVariable Long id){
        subOrderService.selectIdUser(id);
        return Result.success();
    }

    /** 查询子订单物流信息 */
    @GetMapping("/{id}/logistics")
    public Result<SubOrderVO> selectId(@PathVariable Long id){
        return Result.success(new SubOrderVO(subOrderService.selectId(id)));
    }

}
