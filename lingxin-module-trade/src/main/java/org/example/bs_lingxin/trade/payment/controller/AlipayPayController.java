package org.example.bs_lingxin.trade.payment.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.trade.payment.dto.PaymentCreateDTO;
import org.example.bs_lingxin.trade.payment.dto.PaymentRefundDTO;
import org.example.bs_lingxin.trade.payment.service.AlipayPayService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/** 支付宝支付同步跳转页面 */
@Slf4j
@RestController
@RequestMapping("/api/alipay")
public class AlipayPayController {

    private final AlipayPayService alipayPayService;

    public AlipayPayController(AlipayPayService alipayPayService) {
        this.alipayPayService = alipayPayService;
    }

    @PostMapping(value = "/pay",produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    private String pay(@RequestBody PaymentCreateDTO paymentCreateDTO){
        return alipayPayService.bulidPagePayForm(paymentCreateDTO.getOrderNo(), String.valueOf(paymentCreateDTO.getTotalAmount()),paymentCreateDTO.getReason());
    }

    /** 支付宝支付成功后的同步跳转提示页 */
    @GetMapping("/return")
    public String returnpage(){
        return "<h2>支付已提交，结果以订单状态为准</h2>";
    }

}
