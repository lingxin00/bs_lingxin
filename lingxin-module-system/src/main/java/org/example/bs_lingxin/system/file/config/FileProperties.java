package org.example.bs_lingxin.system.file.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Data
@Component
@ConfigurationProperties(prefix = "lingxin.file")
public class FileProperties {
    //存储路径
    @Value("${lingxin.file.dir}")
    private String dir = "./upload/";
    //请求前缀
    @Value("${lingxin.file.url-prefix}")
    private String urlPrefix = "/upload";

    @PostConstruct
    private void init() throws IOException {
        //将相对路径解析为绝对路径，并消除 .、.. 及多余分隔符。
        Path p = Paths.get(dir).toAbsolutePath().normalize();
        //递归创建目录及缺失的父目录；目录已存在时不会报错（幂等）。
        Files.createDirectories(p);
        //把 Windows 反斜杠统一为正斜杠，保证路径字符串跨平台一致，并补上结尾 /，便于后续直接拼接文件名。
        this.dir = p.toString().replace('\\', '/') + "/";
    }
}
