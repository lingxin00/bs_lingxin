package org.example.bs_lingxin.trade.aftersale.service;

import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderAuditDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderCreateDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderPageQueryDTO;
import org.example.bs_lingxin.trade.aftersale.entity.ReturnOrder;

import java.util.List;

public interface ReturnOrderService {

    void createReturnOrder(ReturnOrderCreateDTO returnOrderCreateDTO);

    List<ReturnOrder> returnOrderPage(ReturnOrderPageQueryDTO returnOrderPageQueryDTO);

    ReturnOrder selectId(Long id);

    void ReturnOrderSelectId(Long id,ReturnOrderAuditDTO returnOrderAuditDTO);

    List<ReturnOrder> returnOrderPageAdmin(ReturnOrderPageQueryDTO returnOrderPageQueryDTO);

    void returnOrderMerchant(Long id);
}
