package com.cqut.secondhand.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

/**
 * 将本地 uploads 目录映射为 /uploads/** 静态访问（与 SecurityConfig 放行一致）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = Paths.get(uploadBaseDir).toAbsolutePath().normalize().toString();
        if (!path.endsWith(File.separator)) {
            path = path + File.separator;
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + path.replace("\\", "/"));
    }
}
