package com.blog.module.user.controller;

import com.blog.common.dto.Result;
import com.blog.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户认证 Controller — 登录和获取当前用户信息
 *
 * ========== Authentication 参数是怎么来的？ ==========
 * SecurityConfig 的 JwtAuthenticationFilter 在每次请求时从 Token 中解析出 userId，
 * 写入 SecurityContextHolder。Spring Security 会自动把这个 userId 注入到
 * Controller 方法的 Authentication 参数中。
 *
 * 所以在 getUserInfo 方法里，你不需要从请求头手动解析 Token，
 * authentication.getPrincipal() 直接拿到当前用户 ID。
 */
//
@RestController
//构造器注入
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 登录 — 验证用户名密码，返回 JWT Token
     * 前端拿到 Token 后存入 localStorage，之后每次请求在 Header 带上：
     *   Authorization: Bearer <token>
     */
    @PostMapping("/api/admin/login")
    public Result<Map<String, String>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String token = userService.login(username, password);
        return Result.ok(Map.of("token", token));  // Map.of("token", token) = {"token": "xxx"}
    }

    /**
     * 获取当前登录用户信息（用于管理后台显示"你好，xxx"）
     * Authentication 对象由 Spring Security 自动注入，不需要前端传参
     */
    @GetMapping("/api/admin/user")
    public Result<?> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();  // Principal 里面存的就是 userId
        return Result.ok(userService.getUserInfo(userId));
    }
}
