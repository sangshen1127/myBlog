package com.blog.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置 — 自定义序列化方式
 *
 * ========== Redis 是什么？ ==========
 * Redis 是一个内存数据库，读写速度比 MySQL 快 100+ 倍。
 * 本项目用它做缓存：热门文章、站点配置、标签列表等频繁读取的数据存在 Redis 里，
 * 不用每次都查 MySQL，减轻数据库压力。
 *
 * ========== 为什么要自定义序列化？ ==========
 * 默认的 JDK 序列化存到 Redis 是二进制格式，不可读也不兼容其他语言。
 * 这里改成 JSON 格式，存在 Redis 里的数据人类可读，也方便调试。
 *
 * ========== 序列化器分工 ==========
 * Key 序列化器   → StringRedisSerializer         → 存字符串（简单可读）
 * Value 序列化器 → GenericJackson2JsonRedisSerializer → 存 JSON（支持复杂对象）
 * Hash Key/Value → 同理
 */
@Configuration
public class RedisConfig {

    /**
     * RedisTemplate 是 Spring 操作 Redis 的核心工具类
     * 注入这个 Bean 后，Service 里直接：
     *   redisTemplate.opsForValue().get("key")   → 读
     *   redisTemplate.opsForValue().set("key", value, 30, MINUTES) → 写（30分钟过期）
     *   redisTemplate.delete("key")              → 删
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        // 创建支持 Java 8 时间类型（LocalDateTime）的 ObjectMapper
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());  // 让 Jackson 能序列化 LocalDateTime
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);  // 时间格式化为字符串而非时间戳

        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(mapper);

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);  // 连接工厂（Spring Boot 自动配置好了）

        // 设置各种序列化器
        template.setKeySerializer(new StringRedisSerializer());       // key 存字符串
        template.setValueSerializer(serializer);                      // value 存 JSON
        template.setHashKeySerializer(new StringRedisSerializer());   // Hash 的 key 存字符串
        template.setHashValueSerializer(serializer);                  // Hash 的 value 存 JSON
        return template;
    }
}
