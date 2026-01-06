package com.dawnbook.xxd.config;

import com.dawnbook.xxd.interceptor.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web MVC配置类
 * 用于注册拦截器、配置路径映射等
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final PermissionInterceptor permissionInterceptor;
    private final CurrentUserArgumentResolver currentUserArgumentResolver;

    public WebMvcConfig(PermissionInterceptor permissionInterceptor,
                        CurrentUserArgumentResolver currentUserArgumentResolver) {
        this.permissionInterceptor = permissionInterceptor;
        this.currentUserArgumentResolver = currentUserArgumentResolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册权限拦截器, 拦截所有/api/**路径的请求
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")
                // 排除认证相关的接口, 因为这些接口需要公开访问
                .excludePathPatterns("/api/auth/login")
                .excludePathPatterns("/api/admin/auth/login")
                .excludePathPatterns("/api/auth/register")
                .excludePathPatterns("/api/auth/captcha")
                .excludePathPatterns("/index")
                // 排除Swagger相关的接口, 因为这些接口需要公开访问
                .excludePathPatterns(
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/swagger-ui/index.html",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/configuration/**",
                        "/webjars/**",
                        "/swagger-ui/favicon.ico",
                        "/api/swagger-ui.html",
                        "/api/swagger-ui/**",
                        "/api/swagger-ui/index.html",
                        "/api/v3/api-docs/**",
                        "/api/swagger-resources/**",
                        "/api/configuration/**",
                        "/api/webjars/**",
                        "/api/swagger-ui/favicon.ico",
                        // 排除首页、文章列表、分类和标签接口
                        "/api/index/**",
                        "/api/article",
                        "/api/category/**",
                        "/api/tag/**"
                );
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        // 注册自定义参数解析器, 用于处理@CurrentUser注解
        resolvers.add(currentUserArgumentResolver);
    }
}