package com.blog.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置 — 分页插件
 *
 * ========== MyBatis-Plus 是什么？ ==========
 * MyBatis-Plus 是对 MyBatis 的增强，最大的好处是：
 * 不用写任何 SQL，就能完成增删改查！
 *
 * 比如你想查 ID=1 的文章：
 *   articleMapper.selectById(1L)           → SELECT * FROM article WHERE id=1
 * 你想查所有已发布的文章：
 *   articleMapper.selectList(wrapper)      → SELECT * FROM article WHERE is_published=1
 * 你想分页查（第1页，每页10条）：
 *   articleMapper.selectPage(page, wrapper) → SELECT ... LIMIT 0,10
 *
 * ========== 分页插件为什么需要单独配置？ ==========
 * MyBatis-Plus 的分页功能需要安装这个拦截器才能生效。
 * PaginationInnerInterceptor 会在 SQL 执行前自动加上 LIMIT 子句。
 * DbType.MYSQL 告诉它数据库是 MySQL，生成的 SQL 语法要符合 MySQL 规范。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件：自动在执行 SQL 时加上 LIMIT offset, count
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
