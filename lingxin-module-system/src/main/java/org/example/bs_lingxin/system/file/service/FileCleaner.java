package org.example.bs_lingxin.system.file.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.example.bs_lingxin.system.file.config.FileProperties;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 异步删除文件
 * */
@Component
public class FileCleaner {
    private final FileProperties props;

    public FileCleaner(FileProperties props) {
        this.props = props;
    }


    @Async("logExecutor")
    public void deleteQuietly(String objectKey) {
        try {
            //构造基准根目录
            Path root = Paths.get(props.getDir()).toAbsolutePath().normalize();
            //Files.deleteIfExists 文件存在 → 删除并返回 true
            Files.deleteIfExists(root.resolve(objectKey).normalize());
        } catch (IOException ignored) {
        }
    }
}
