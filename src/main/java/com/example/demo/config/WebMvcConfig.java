package com.example.demo.config;

import com.example.demo.interceptor.JwtAuthenticationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthenticationInterceptor jwtAuthenticationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 对所有API路径（除了认证相关）应用JWT拦截器
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/logout", "/api/public/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 处理前端路由
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/", "classpath:/static/index.html")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        // 检查请求是否是API请求
                        if (resourcePath.startsWith("/api/")) {
                            return super.getResource(resourcePath, location);
                        }
                        
                        // 对于非API请求，返回index.html以支持前端路由
                        Resource resource = location.createRelative(resourcePath);
                        if (resource.exists() && resource.isReadable()) {
                            return resource;
                        } else {
                            // 返回index.html以支持前端路由
                            return new ClassPathResource("/static/index.html");
                        }
                    }
                });
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 映射根路径到index.html
        registry.addViewController("/").setViewName("forward:/index.html");
        // 映射其他前端路由到index.html
        registry.addViewController("/{spring:\\w+}")
                .setViewName("forward:/index.html");
        registry.addViewController("/**")
                .setViewName("forward:/index.html");
    }
}