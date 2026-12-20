package org.example.bs_lingxin.trade.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.trade.order.dto.OrderCreateDTO;
import org.example.bs_lingxin.trade.order.dto.OrderPageQueryDTO;
import org.example.bs_lingxin.trade.order.entity.MainOrder;
import org.example.bs_lingxin.trade.order.service.MainOrderService;
import org.example.bs_lingxin.trade.order.service.impl.MainOrderServiceImpl;
import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class OrderPayCallbackService {

    private final MainOrderService mainOrderService;
    private final PaymentService paymentService;

    public OrderPayCallbackService(MainOrderService mainOrderService, PaymentService paymentService) {
        this.mainOrderService = mainOrderService;
        this.paymentService = paymentService;
    }

    /**
     * 返回 true 表示本次真的改了状态；false 表示之前已处理过（重复通知）。
     */
    public boolean markPaid(String outTradeNo, String tradeNo, BigDecimal amount){
        OrderPageQueryDTO queryDTO = new OrderPageQueryDTO();
        OrderCreateDTO dto = new OrderCreateDTO();
        PaymentCreateDTO paymentCreateDTO = new PaymentCreateDTO();
        queryDTO.setOrderNo(outTradeNo);
        List<MainOrder> mainOrders = mainOrderService.selectPageOrder(queryDTO);
        if (mainOrders == null ||mainOrders.isEmpty()){
            log.error("查询不到订单，请重试");
            return false;
        }
        queryDTO.setAmount(amount);
        mainOrders = mainOrderService.selectPageOrder(queryDTO);
        if (mainOrders == null ||mainOrders.isEmpty()){
            log.error("订单金额错误，请重试");
            return false;
        }

        dto.setOrderNo(outTradeNo);
        dto.setPayStatus(1);
        mainOrderService.updateOrder(dto);
        paymentCreateDTO.setOrderNo(outTradeNo);
        paymentCreateDTO.setTotalAmount(amount);
        paymentService.updatePayment(paymentCreateDTO);

        return true;
    }
}
