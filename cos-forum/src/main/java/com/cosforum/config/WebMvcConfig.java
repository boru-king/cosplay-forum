package com.cosforum.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问（使用相对路径）
        Path uploadDirPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        String uploadDirUri = uploadDirPath.toUri().toString();
        
        // 标准上传路径映射
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadDirUri);
                
        // 兼容旧数据或错误路径：允许直接访问根目录下的图片文件
        registry.addResourceHandler("/*.jpg", "/*.jpeg", "/*.png", "/*.gif", "/*.webp", "/*.bmp")
                .addResourceLocations(uploadDirUri);
    }
}

