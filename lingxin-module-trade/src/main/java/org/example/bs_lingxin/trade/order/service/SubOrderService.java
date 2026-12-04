package org.example.bs_lingxin.trade.order.service;

import org.example.bs_lingxin.trade.order.dto.SubOrderShipDTO;
import org.example.bs_lingxin.trade.order.entity.SubOrder;

public interface SubOrderService {

    void addSub(Long id,SubOrderShipDTO subOrderShipDTO);

    void selectId(Long id);

    void selectIdUser(Long id);
}
