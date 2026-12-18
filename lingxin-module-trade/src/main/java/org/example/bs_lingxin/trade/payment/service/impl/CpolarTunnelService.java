package org.example.bs_lingxin.trade.payment.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;


/**
 * 从 cpolar 本地 Web UI 读取当前隧道的 HTTPS 公网地址
 * 读到后缓存 60 秒，避免每笔订单都登录一次
 * */
@Slf4j
@Component
public class CpolarTunnelService {
    @Value("${cpolar.web-ui:http://127.0.0.1:9200/api/v1}")
    private String apiBase;
    @Value("${cpolar.email}")
    private String email;
    @Value("${cpolar.password}")
    private String password;
    @Value("${cpolar.tunnel-name}")
    private String tunnelName;

    private final RestClient client = RestClient.create();
    //volatile 保证多线程间的可见性
    private volatile String cachedUrl;
    private volatile long cachedAt;

    /**
     * 返回公网基址字符串
     * */
    public String getPublicBaseUrl(){
        //取当前毫秒时间戳，用于缓存有效期计算
        long now = Instant.now().toEpochMilli();
        if (cachedUrl != null && now - cachedAt < 60_000){
            return cachedUrl;
        }
        synchronized (this){
            if (cachedUrl != null && Instant.now().toEpochMilli() - cachedAt < 60_000){
                return cachedUrl;
            }
            try {
                //调用 login() 获取认证令牌
                String token = login();
                //用令牌查询 HTTPS 隧道地址
                String url = findHttpsUrl(token);
                if (url != null){
                    cachedUrl = url;
                    //记录写入时刻，作为 60 秒计时的起点
                    cachedAt = Instant.now().toEpochMilli();
                    log.info("cpolar 当前公网地址: {}", url);
                    return url;
                }
            }catch (Exception e){
                log.warn("读取 cpolar 域名失败，将使用兜底地址: {}", e.getMessage());
            }
            return null;
        }
    }

    /**
     * 接收令牌，返回 HTTPS 地址。
     * */
    private String findHttpsUrl(String token) {
        //发起 GET 请求。
        JsonNode node = client.get()
                .uri(apiBase + "/tunnels")
                .header("Authorization","Bearer "+token)
                //执行请求并把响应解析为 JsonNode
                .retrieve().body(JsonNode.class);
        if (node != null) {
            //取 JSON 中的 data.items 数组并遍历，每个 item 是一条隧道记录
            for (JsonNode item : node.path("data").path("items")){
                String name =item.path("name").asString();
                String status = item.path("status").asString();
                //正确取公网地址
                String url = item.path("public_url").asString();
                if (tunnelName.equals(name) && "active".equalsIgnoreCase(status) && url.startsWith("https://")){
                    return url.endsWith("/") ? url.substring(0,url.length() - 1) : url;
                }
            }
        }
        return null;
    }

    /**
     * 获取认证令牌
     * */
    private String login(){
        //发起 POST 请求
        JsonNode node = client.post()
                .uri(apiBase + "/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email",email,"password",password))
                .retrieve().body(JsonNode.class);
        if (node != null) {
            return node.path("data").path("token").asString();
        }
        return null;
    }
}
