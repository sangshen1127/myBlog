package com.blog.common.config;

import com.blog.common.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Spring Security 安全配置 — 整个安保系统的"总闸"
 *
 * ========== 核心策略：JWT 无状态认证 ==========
 * 传统的 Session 认证：用户登录后服务器记录 Session → 每次请求查 Session → 内存占用大
 * JWT 无状态认证：用户登录后服务器发一个 Token → 之后每次请求带 Token → 服务器不用记任何东西
 *
 * ========== 这里的规则该怎么读？ ==========
 * 从 .authorizeHttpRequests() 开始往下看，每条规则按顺序匹配：
 *   ① GET 访问 /api/articles/** 的全部路径 → permitAll() = 公开，不需要登录
 *   ② POST /api/comments              → 公开，游客也能评论
 *   ③ OPTIONS 请求全部放行             → 浏览器跨域预检请求，不放行的话前端会报 CORS 错误
 *   ④ /api/admin/login                → 公开（否则没法登录）
 *   ⑤ /api/admin/**                   → 需要登录认证
 *   ⑥ 其他全部放行
 *
 * ========== 过滤器链 ==========
 * HTTP 请求进来 → JwtAuthenticationFilter（在 UsernamePasswordAuthenticationFilter 之前执行）
 *              → 提取 Authorization Header 里的 Bearer Token
 *              → 校验 Token → 如果有效，把用户信息写入 SecurityContext
 *              → 请求继续往后走（到 Controller）
 */
@Slf4j
@Configuration  // 告诉 Spring 这是一个 Java 配置类（替代 XML 配置）
@EnableWebSecurity  // 开启 Spring Security 的 Web 安全功能
@RequiredArgsConstructor  // Lombok：自动生成包含所有 final 字段的构造方法
public class SecurityConfig {

    private final JwtUtil jwtUtil;

    /**
     * 密码加密器 — 用户密码不存明文，存的是 BCrypt 加密后的密文
     * 验证时用 matches(明文, 密文) 比较
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 安全过滤器链 — 这是 Spring Security 的"配置中心"
     * 每个 .xxx() 方法都在配置一种安全策略
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF 防护（前后端分离 + JWT 认证不需要 CSRF）
            .csrf(csrf -> csrf.disable())
            // 设置 Session 策略为无状态（不创建 Session，全靠 JWT）
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // URL 授权规则 — 这是最核心的配置
            .authorizeHttpRequests(auth -> auth
                // ====== 公开接口：任何人（包括不登录的人）都可以访问 ======
                .requestMatchers(HttpMethod.GET,
                    "/api/articles/**", "/api/tags", "/api/comments/**",
                    "/api/friends", "/api/anime", "/api/gallery", "/api/config/site",
                    "/api/rss", "/uploads/**"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/comments").permitAll()  // 游客可以提交评论
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()  // 跨域预检请求放行
                .requestMatchers("/api/admin/login").permitAll()  // 登录接口放行
                // ====== 管理接口：必须登录（请求头带有效 Token）==========
                .requestMatchers("/api/admin/**").authenticated()
                // ====== 默认兜底：全部放行 ======
                .anyRequest().permitAll()
            )
            // 在 Spring Security 的默认认证过滤器之前，插入我们的 JWT 过滤器
            .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * JWT 认证过滤器 — 每个 HTTP 请求进来时都会执行一次
     * 继承 OncePerRequestFilter 保证每个请求只执行一次（不会因请求转发重复执行）
     *
     * ========== 执行流程 ==========
     * 1. 从请求头提取 Bearer Token
     * 2. 校验 Token 是否有效
     * 3. 如果有效，把用户 ID 写入 SecurityContext（后续 Controller 可以拿到当前用户是谁）
     * 4. 不管有没有 Token，都继续执行 filterChain.doFilter()（放行请求）
     */
    @RequiredArgsConstructor
    static class JwtAuthenticationFilter extends OncePerRequestFilter {

        private final JwtUtil jwtUtil;

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            String token = extractToken(request);

            // Token 存在且有效 → 设置认证信息，让 Spring Security 知道"这个请求是谁发的"
            if (StringUtils.hasText(token) && jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                // 创建一个认证令牌，Principal=userId, Credentials=null（JWT不需要密码）, Authorities=空列表
                var authentication = new org.springframework.security.authentication
                        .UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                // 存入 Security 上下文（线程级别，请求结束自动清除）
                org.springframework.security.core.context.SecurityContextHolder
                        .getContext().setAuthentication(authentication);
            }

            // 无论如何都放行 — 有无 Token 的区别由上面 authorizeHttpRequests 规则决定
            filterChain.doFilter(request, response);
        }

        /**
         * 从 HTTP 请求头提取 Bearer Token
         * Header 格式：Authorization: Bearer eyJhbG...xxx
         * 提取 "Bearer " 后面的部分（substring(7) = 跳过前 7 个字符 "Bearer "）
         */
        private String extractToken(HttpServletRequest request) {
            String bearerToken = request.getHeader("Authorization");
            if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
            return null;
        }
    }
}
