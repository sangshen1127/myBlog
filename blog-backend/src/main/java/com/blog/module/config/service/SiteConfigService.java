package com.blog.module.config.service;

import com.blog.module.config.entity.SiteConfig;
import com.blog.module.config.mapper.SiteConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 站点配置 Service — 单行配置表的缓存读写
 *
 * ========== 缓存策略 ==========
 * 站点配置读取非常频繁（每次打开首页都要读），但几乎不改。
 * 所以用 Redis 缓存 1 小时，改的时候删缓存，下次读自动回种。
 *
 * ========== 兼容处理 ==========
 * 之前用 Java 序列化存 Redis 的时候可能出现 LinkedHashMap 格式，
 * 不是 SiteConfig 类型，instanceof 检测不通过时删掉缓存重新从 MySQL 读。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteConfigService {

    private final SiteConfigMapper configMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取站点配置 — 先查 Redis 缓存，没有再查 MySQL
     */
    public SiteConfig getSiteConfig() {
        // 查 Redis 缓存
        Object cached = redisTemplate.opsForValue().get("site:config");
        if (cached instanceof SiteConfig sc) {
            return sc;  // 缓存命中，直接返回
        }
        // 旧格式缓存（LinkedHashMap 等），删掉重查
        if (cached != null) {
            redisTemplate.delete("site:config");
        }

        // 查 MySQL（id 固定为 1，因为 site_config 表只有一行数据）
        SiteConfig config = configMapper.selectById(1L);
        if (config != null) {
            // 写入 Redis，缓存 1 小时
            redisTemplate.opsForValue().set("site:config", config, 1, TimeUnit.HOURS);
        }
        return config;
    }

    /**
     * 更新站点配置 — 更新 MySQL，然后删除 Redis 缓存
     * 删除缓存比更新缓存更简单安全：下次读取时会自动从 MySQL 重新加载
     */
    public SiteConfig updateSiteConfig(SiteConfig config) {
        config.setId(1L);  // 强制设置 id=1，确保更新的是同一行
        configMapper.updateById(config);
        redisTemplate.delete("site:config");  // 让缓存失效
        return getSiteConfig();  // 返回最新数据
    }
}
