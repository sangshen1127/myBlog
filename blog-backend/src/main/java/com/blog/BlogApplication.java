package com.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 二次元博客 - 启动类（整个项目的入口）
 *
 * ========== 新手必读：这个类做了什么 ==========
 * @SpringBootApplication 是 Spring Boot 最核心的注解，它相当于同时开了三个功能：
 *   ┌─ @SpringBootConfiguration ─ 允许在这个类里定义 @Bean 配置方法
 *   ├─ @EnableAutoConfiguration ─ 自动配置：引入什么 jar 包就自动配什么，
 *   │      比如引入了 MyBatis-Plus，它就自动帮你配好数据源、扫描 Mapper
 *   └─ @ComponentScan ─ 从 com.blog 包开始向下扫描所有
 *  *         @Component / @Service / @Controller 注解的类，纳入 Spring 容器管理
 *
 * main() 方法的执行流程：
 *   SpringApplication.run() → 读取 application.yml → 连接 MySQL 和 Redis
 *   → 扫描所有 Bean → 启动内嵌 Tomcat（默认 8080 端口）→ 等待 HTTP 请求
 *
 * ========== 建议学习顺序 ==========
 * 如果你是新手，建议按这个顺序看代码：
 * ① Controller 层（了解有哪些 API 接口，URL 和参数长什么样）
 * ② Service 层（了解业务逻辑怎么写，怎么操作数据库）
 * ③ Config 层（了解框架怎么配置，过滤器怎么工作）
 */
@SpringBootApplication
public class BlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlogApplication.class, args);
    }
}
