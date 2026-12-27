package org.example.bs_lingxin.trade.order.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.order.entity.OrderItem;
import org.example.bs_lingxin.trade.order.service.OrderItemService;
import org.example.bs_lingxin.trade.order.vo.OrderItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 订单明细接口：按 ID 查询订单项详情 */
@Slf4j
@RestController
@RequestMapping("/api/order-item")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    /** 按 ID 查询订单明细详情 */
    @GetMapping("/{id}")
    public Result<OrderItemVO> selectId(@PathVariable Long id){
        OrderItem orderItem = orderItemService.selectId(id);
        return Result.success(new OrderItemVO(orderItem));
    }
}
