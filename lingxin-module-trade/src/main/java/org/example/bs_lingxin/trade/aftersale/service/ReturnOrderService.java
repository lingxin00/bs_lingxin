package org.example.bs_lingxin.trade.aftersale.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderAuditDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderCreateDTO;
import org.example.bs_lingxin.trade.aftersale.dto.ReturnOrderPageQueryDTO;
import org.example.bs_lingxin.trade.aftersale.entity.ReturnOrder;

public interface ReturnOrderService {

    void createReturnOrder(ReturnOrderCreateDTO returnOrderCreateDTO);

    PageResult<ReturnOrder> returnOrderPage(ReturnOrderPageQueryDTO returnOrderPageQueryDTO);

    ReturnOrder selectId(Long id);

    void ReturnOrderSelectId(Long id, ReturnOrderAuditDTO returnOrderAuditDTO);

    PageResult<ReturnOrder> returnOrderPageAdmin(ReturnOrderPageQueryDTO returnOrderPageQueryDTO);

    void returnOrderMerchant(Long id);
}
