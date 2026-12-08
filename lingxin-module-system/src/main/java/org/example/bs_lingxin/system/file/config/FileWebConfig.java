package org.example.bs_lingxin.system.file.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class FileWebConfig implements WebMvcConfigurer {
    private final FileProperties props;
    public FileWebConfig(FileProperties props) { this.props = props; }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(props.getUrlPrefix() + "/**")
                .addResourceLocations("file:" + props.getDir());
    }
}
