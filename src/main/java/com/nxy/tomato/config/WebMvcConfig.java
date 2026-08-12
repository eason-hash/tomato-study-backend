package com.nxy.tomato.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 浏览器请求 /uploads/xxx.pdf → 映射到磁盘 uploads/ 目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:F:/DIYcoding/tomato-study-backend/uploads/");
    }
}
