package org.example.bs_lingxin.trade.payment.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.example.bs_lingxin.trade.payment.dto.PaymentPageQueryDTO;
import org.example.bs_lingxin.trade.payment.entity.Payment;
import org.example.bs_lingxin.trade.payment.service.PaymentService;
import org.example.bs_lingxin.trade.payment.vo.PaymentVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 支付单接口：创建、分页、详情与更新支付单 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService){
        this.paymentService=paymentService;
    }

    /** 创建支付单 */
    @PostMapping("/create")
    public Result<Void> addPayment(@Valid @RequestBody PaymentCreateDTO paymentCreateDTO){
        paymentService.addPayment(paymentCreateDTO);
        return Result.success();
    }

    /** 分页查询支付流水 */
    @GetMapping("/page")
    public Result<PageResult<PaymentVO>> paymentPage(@Valid @ModelAttribute PaymentPageQueryDTO paymentPageQueryDTO){
        return Result.success(paymentService.selectPagePayment(paymentPageQueryDTO).map(PaymentVO::new));
    }

    /** 按支付单号查询支付单 */
    @GetMapping("/{paymentNo}")
    public Result<List<PaymentVO>> paymentId(@PathVariable String paymentNo){
        List<Payment> payments = paymentService.selectPaymentId(paymentNo);
        return Result.success(payments.stream().map(PaymentVO::new).toList());
    }

    /** 更新支付单信息 */
    @PutMapping("/update")
    public Result<Void> paymentUpdate(@Valid @RequestBody PaymentCreateDTO paymentCreateDTO){
        paymentService.updatePayment(paymentCreateDTO);
        return Result.success();
    }
}
