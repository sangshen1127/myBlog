package com.blog.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置 — 跨域 & 静态资源映射
 *
 * ========== 什么是跨域（CORS）？ ==========
 * 浏览器安全策略：一个域名下的 JS 默认不能请求另一个域名的 API
 *   前端跑在  http://localhost:5173  (Vite dev server)
 *   后端跑在  http://localhost:8080  (Spring Boot)
 *   浏览器会拦截！所以需要后端声明"我允许 http://localhost:5173 跨域访问我"
 *
 * ========== allowedOriginPatterns vs allowedOrigins ==========
 * allowedOriginPatterns("*") 使用通配符模式匹配，比 allowedOrigins 更灵活
 * 开发环境允许 localhost:5173，生产环境允许实际域名
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 上传文件存储路径，从配置文件读取，默认 ./uploads/ */
    @Value("${upload.path:./uploads/}")
    private String uploadPath;

    /**
     * 跨域配置 — 告诉浏览器哪些前端域名可以访问这个后端
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")        // 所有接口都允许跨域
                .allowedOriginPatterns("*", "http://localhost:5173")  // 允许的前端地址
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的 HTTP 方法
                .allowedHeaders("*")       // 允许所有请求头
                .allowCredentials(true)    // 允许携带 Cookie/Token
                .maxAge(3600);             // 预检请求缓存时间（秒），同源请求不用每次都发 OPTIONS
    }

    /**
     * 静态资源映射 — 让浏览器能通过 /uploads/xxx 访问上传的图片
     * 比如：用户访问 http://localhost:8080/uploads/abc.png
     *     → 实际返回磁盘上的 /app/uploads/abc.png（或 ./uploads/abc.png）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);  // "file:" 前缀表示本地文件系统
    }
}
