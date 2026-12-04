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

@Slf4j
@RestController
@RequestMapping("/api/order-item")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping("/{id}")
    public Result<?> selectId(@PathVariable @Valid Long id){
        OrderItem orderItem = orderItemService.selectId(id);
        return Result.success(new OrderItemVO(orderItem));
    }
}
