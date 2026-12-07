package com.wolfsport.wolfsport.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.wolfsport.wolfsport.service.FileStorageService;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    public WebConfig(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(false)).addPathPatterns("/cart/**", "/orders/**");
        registry.addInterceptor(new AuthInterceptor(true)).addPathPatterns("/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = fileStorageService.getRoot().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        // Ảnh mới tải lên đọc ngay từ thư mục src (không cần build lại),
        // ảnh có sẵn đọc từ classpath
        registry.addResourceHandler("/images/**")
                .addResourceLocations(location, "classpath:/static/images/");
    }
}