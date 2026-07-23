package com.blog.module.config.controller;

import com.blog.common.dto.Result;
import com.blog.module.config.entity.SiteConfig;
import com.blog.module.config.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 站点配置 Controller
 *
 * 获取站点配置是公开的（前端首页需要标题等），
 * 修改配置需要登录（/api/admin/ 路径）
 */
@RestController
@RequiredArgsConstructor
public class ConfigController {

    private final SiteConfigService configService;

    /** 获取站点全局配置（首页加载时调用） */
    @GetMapping("/api/config/site")
    public Result<SiteConfig> getSiteConfig() {
        return Result.ok(configService.getSiteConfig());
    }

    /** 修改站点配置（管理后台的"站点设置"页面） */
    @PutMapping("/api/admin/config/site")
    public Result<SiteConfig> update(@RequestBody SiteConfig config) {
        return Result.ok(configService.updateSiteConfig(config));
    }
}
