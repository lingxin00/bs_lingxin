package org.example.bs_lingxin.trade.order.service.impl;

import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.trade.order.entity.OrderItem;
import org.example.bs_lingxin.trade.order.mapper.OrderItemMapper;
import org.example.bs_lingxin.trade.order.service.OrderItemService;
import org.springframework.stereotype.Service;

/** 订单明细业务实现：按 ID 查询明细 */
@Service
public class OrderItemServiceimpl implements OrderItemService {

    private final OrderItemMapper orderItemMapper;

    public OrderItemServiceimpl(OrderItemMapper orderItemMapper) {
        this.orderItemMapper = orderItemMapper;
    }

    /**
     * 获取订单明细详情
     * */
    @Override
    public OrderItem selectId(Long id) {
        OrderItem orderItem = orderItemMapper.selectById(id);
        if (orderItem == null){
            throw new BusinessException(ResultCode.DATA_QUERY_FAILED);
        }
        return orderItem;
    }
}
