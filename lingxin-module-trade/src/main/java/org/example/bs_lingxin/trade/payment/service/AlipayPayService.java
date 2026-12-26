package org.example.bs_lingxin.trade.payment.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePayModel;
import com.alipay.api.request.AlipayTradeAdvanceConsultRequest;
import com.alipay.api.response.AlipayTradeAdvanceConsultResponse;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AlipayPayService {

    @Resource
    private  AlipayClient alipayClient;

    @Resource
    private  CpolarTunnelService cpolarTunnelService;

    @Value("${alipay.gateway-url}")
    private String fallbackBaseUrl;


    /**
     *  向支付宝发起支付请求
     * */
    public String bulidPagePayForm(String outTradeNo, String totalAmount, String subject){
        try {
            AlipayTradeAdvanceConsultRequest req = new AlipayTradeAdvanceConsultRequest();
            AlipayTradePayModel model = new AlipayTradePayModel();
            model.setOutTradeNo(outTradeNo);                       //系统订单号，必须唯一
            model.setTotalAmount(totalAmount);                      //单位（元）
            model.setSubject(subject);                              // 不能含 / = & 等特殊字符
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            req.setBizModel(model);
            String base = cpolarTunnelService.getPublicBaseUrl();
            if (base == null || base.isBlank()){
                base = fallbackBaseUrl;
            }
            if (base == null || base.isBlank()){
                throw new RuntimeException("拿不到 cpolar 公网地址，请检查 cpolar 客户端");
            }
            req.setNotifyUrl(base + "/api/alipay/notify");
            req.setReturnUrl(base + "/api/alipay/notify");

            AlipayTradeAdvanceConsultResponse resp = alipayClient.pageExecute(req,"POST");
            if (!resp.isSuccess()){
                log.error("生成支付宝支付表单失败: code={}, msg={}, subMsg={}",resp.getCode(), resp.getMsg(), resp.getSubMsg());
                throw new RuntimeException("创建交易失败: " + resp.getSubMsg());
            }
            log.info("生成支付表单成功: outTradeNo={}", outTradeNo);
            return resp.getBody();                    // HTML 表单，直接输出给浏览器
        } catch (AlipayApiException e) {
            throw new RuntimeException("创建支付宝交易异常", e);
        }
    }
}
