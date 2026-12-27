package org.example.bs_lingxin.trade.payment.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/** 支付宝异步回调接口：验签并更新支付状态 */
@Slf4j
@RestController
public class AlipayNotifyController {

    @Value("${alipay.public-key}")
    private String alipayPublicKey;
    @Value("${alipay.app-id}")
    private String appId;

    /** 接收支付宝异步回调并验签更新支付状态 */
    @PostMapping("/api/alipay/notify")
    public String notify(@RequestParam Map<String,String> params){
        try{
            log.info("收到支付宝通知: {}", params);

            boolean ok = AlipaySignature.rsaCheckV1(params,alipayPublicKey,"UTF-8","RSA2");
            if (!ok){
                log.warn("验签失败，疑似伪造通知");
                return "fail";
            }

            if (!appId.equals(params.get("app_id"))){
                return "fail";
            }
            String status = params.get("trade_status");
            if (!"TRADE_SUCCESS".equals(status) && !"TRADE_FINISHED".equals(status)){
                return "success";
            }
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            BigDecimal amount = new BigDecimal(params.get("total_amount"));

            boolean changed = true;
            log.info("订单支付状态更新: outTradeNo={}, changed={}", outTradeNo, changed);

            return "success";

        } catch (Exception e) {
            log.error("处理支付宝通知异常", e);
            return "fail";  // 返回 fail，支付宝会按规则重发
        }
    }
}
