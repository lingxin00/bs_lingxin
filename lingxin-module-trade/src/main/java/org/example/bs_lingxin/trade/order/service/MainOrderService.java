package org.example.bs_lingxin.trade.order.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.trade.order.dto.OrderCreateDTO;
import org.example.bs_lingxin.trade.order.dto.OrderPageQueryDTO;
import org.example.bs_lingxin.trade.order.entity.MainOrder;

public interface MainOrderService {

    void deleteOrder(Long id);

    MainOrder selectId(Long id);

    PageResult<MainOrder> selectPageOrder(OrderPageQueryDTO orderPageQueryDTO);

    void createOrder(OrderCreateDTO orderCreateDTO);

    void updateOrder(OrderCreateDTO orderCreateDTO);

}
