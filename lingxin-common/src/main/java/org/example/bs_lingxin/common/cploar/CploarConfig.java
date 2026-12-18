package org.example.bs_lingxin.common.cploar;

import jakarta.annotation.PreDestroy;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;


/**
 * 跟随程序自动启动关闭cpolar内网穿透
 * */
@Slf4j
@Component
@Order(1)
@ConditionalOnBooleanProperty(prefix = "cpolar", name = "auto-start")
public class CploarConfig implements ApplicationRunner {
    @Value("${cpolar.exe-path}")
    private String exePath;
    @Value("${cpolar.local-port:8080}")
    private int localPort;
    private final ObjectMapper mapper = new ObjectMapper();
    private Process process;

    @Override
    public void run(@NonNull ApplicationArguments arguments) throws Exception{
        //检查隧道是否再运行
        String exeSting = readPublicUrl();
        if (exeSting != null){
            log.info("cpolar 隧道已在线: {}", exeSting);
            return;
        }
        //等价于命令行执行 cpolar.exe http 8080。
        ProcessBuilder pb = new ProcessBuilder(exePath,"http",String.valueOf(localPort));
        pb.redirectErrorStream(true);
        //真正启动子进程
        process = pb.start();
        //开线程循环读取进程输出并逐行记日志
        new Thread(() -> {
            //以 UTF-8 读取进程输出流；只调一次 getInputStream()
            try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream(),StandardCharsets.UTF_8))){
                String line;
                while ((line = r.readLine()) != null){
                    log.info("[cpolar] {}", line);
                }
            } catch (Exception ignored) { }
        }).start();
        for (int i = 0; i < 20; i++){
            //每次检查隧道是否拿到公网地址
            String url = readPublicUrl();
            if (url != null){
                log.info("cpolar 隧道已建立: {}", url);
                return;
            }
            Thread.sleep(1000);
        }
        log.warn("cpolar 启动后 20 秒内未读到公网地址，请检查 exe-path 与 token");
    }

    /**
     * 返回公网地址字符串，失败返回 null
     * */
    private String readPublicUrl(){
        //请求 cpolar 本地 API
        try (BufferedReader r = new BufferedReader(new InputStreamReader(URI.create("http://127.0.0.1:4040/api/tunnels").toURL().openStream(), StandardCharsets.UTF_8))){
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null){
                sb.append(line);
            }
            //解析 JSON，取出名为 tunnels 的数组节点
            JsonNode tunnels = mapper.readTree(sb.toString()).path("tunnels");
            for (JsonNode tunnel : tunnels){
                //取该隧道的公网地址
                String url = tunnel.path("public_url").asString();
                if (url.startsWith("http://") || url.startsWith("https://")){
                    return url;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    //Spring 容器关闭前自动调用此方法
    @PreDestroy
    private void stop(){
        if (process != null){
            process.destroy();
            log.info("cpolar 进程已关闭");
        }
    }
}