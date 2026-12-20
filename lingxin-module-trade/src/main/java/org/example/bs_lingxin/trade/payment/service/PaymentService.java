package org.example.bs_lingxin.trade.payment.service;


import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.example.bs_lingxin.trade.payment.dto.PaymentPageQueryDTO;
import org.example.bs_lingxin.trade.payment.entity.Payment;

import java.util.List;

public interface PaymentService {

    void addPayment(PaymentCreateDTO paymentCreateDTO);

    List<Payment> selectPagePayment(PaymentPageQueryDTO paymentPageQueryDTO);

    List<Payment> selectPaymentId(String tradeNo);

    void updatePayment(PaymentCreateDTO paymentCreateDTO);
}
