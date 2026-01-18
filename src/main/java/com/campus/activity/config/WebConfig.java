package com.campus.activity.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.campus.activity.config.GlobalDateConverter;

// SpringMVC自定义配置类
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 注册全局日期转换器
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new GlobalDateConverter());
    }

    // 配置静态资源映射（解决上传文件访问问题）
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录下的uploads文件夹路径
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        // 映射URL路径 /uploads/** 到本地文件系统的uploads目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir);
    }
}