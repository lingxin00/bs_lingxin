package org.example.bs_lingxin.trade.payment.controller;

import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.example.bs_lingxin.trade.payment.dto.PaymentPageQueryDTO;
import org.example.bs_lingxin.trade.payment.entity.Payment;
import org.example.bs_lingxin.trade.payment.service.PaymentService;
import org.example.bs_lingxin.trade.payment.vo.PaymentVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/Payment")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService){
        this.paymentService=paymentService;
    }

    @PostMapping("/create")
    public Result<?> addPayment(PaymentCreateDTO paymentCreateDTO){
        paymentService.addPayment(paymentCreateDTO);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<?> paymentPage(PaymentPageQueryDTO paymentPageQueryDTO){
        List<Payment> pagePayment = paymentService.selectPagePayment(paymentPageQueryDTO);
        return Result.success(pagePayment.stream().map(PaymentVO::new).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public Result<?> paymentId(String paymentNo){
        List<Payment> id = paymentService.selectPaymentId(paymentNo);
        return Result.success(id.stream().map(PaymentVO::new).collect(Collectors.toList()));
    }

    @PutMapping("/update")
    public Result<?> paymentUpdate(PaymentCreateDTO paymentCreateDTO){
        paymentService.updatePayment(paymentCreateDTO);
        return Result.success();
    }
}
