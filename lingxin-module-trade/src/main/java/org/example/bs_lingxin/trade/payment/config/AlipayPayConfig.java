package org.example.bs_lingxin.trade.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlipayPayConfig {
    @Value("${alipay.app-id}")
    private String appId;
    @Value("${alipay.private-key}")
    private String privateKey;
    @Value("${alipay.public-key}")
    private String publicKey;
    @Value("${alipay.gateway-url}")
    private String gateWayUrl;

    @Bean
    public AlipayCline alipayCline(){
        // 第 4 参数是响应格式，第 5 参数字符集，第 6 参数支付宝公钥，第 7 参数签名算法
        return new DefaultAlipayCline(gateWayUrl,appId,privateKey,"json","UTF-8",publicKey,"RSA2");
    }
}
