# 二次元个人博客 -- 后端设计文档

## 一、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 主力开发语言 |
| Spring Boot | 3.2.x | Web框架，整合所有组件 |
| MyBatis-Plus | 3.5.x | ORM框架，简化数据库操作 |
| MySQL | 8.0 | 关系型数据库，存储所有业务数据 |
| Redis | 7.x | 缓存热门数据、存储登录Token |
| JWT (jjwt) | 0.12.x | 无状态身份认证 |
| Spring Security | 6.x | 安全框架，保护管理接口 |
| Lombok | 1.18.x | 减少样板代码 |
| Hutool | 5.8.x | Java工具类库 |
| Maven | 3.9+ | 项目构建和依赖管理 |
| Docker | latest | 容器化部署 |

---

## 二、项目结构

采用「按功能分包」的组织方式，每个功能模块自成一包，清晰直观：

```
src/main/java/com/blog/
├── BlogApplication.java              # 启动类
├── common/                            # 公共模块
│   ├── config/                        # Spring配置类
│   │   ├── SecurityConfig.java        #   安全配置
│   │   ├── RedisConfig.java           #   Redis配置
│   │   └── WebConfig.java             #   跨域、静态资源配置
│   ├── exception/                     # 全局异常处理
│   │   ├── GlobalExceptionHandler.java
│   │   └── BusinessException.java     #   自定义业务异常
│   ├── dto/                           # 通用请求/响应对象
│   │   ├── Result.java                #   统一响应格式 {"code":200, "msg":"ok", "data":{}}
│   │   └── PageResult.java            #   分页响应
│   └── util/                          # 工具类
│       ├── JwtUtil.java               #   JWT生成与校验
│       └── FileUtil.java              #   文件上传工具
├── module/
│   ├── user/                          # 用户模块（登录）
│   │   ├── controller/UserController.java
│   │   ├── service/UserService.java
│   │   ├── mapper/UserMapper.java
│   │   └── entity/User.java
│   ├── article/                       # 文章模块
│   │   ├── controller/ArticleController.java
│   │   ├── service/ArticleService.java
│   │   ├── mapper/ArticleMapper.java
│   │   └── entity/Article.java
│   ├── tag/                           # 标签模块
│   │   ├── controller/TagController.java
│   │   ├── service/TagService.java
│   │   ├── mapper/TagMapper.java
│   │   └── entity/Tag.java
│   ├── comment/                       # 评论模块
│   │   ├── controller/CommentController.java
│   │   ├── service/CommentService.java
│   │   ├── mapper/CommentMapper.java
│   │   └── entity/Comment.java
│   ├── friend/                        # 友链模块
│   │   ├── controller/FriendController.java
│   │   ├── service/FriendService.java
│   │   ├── mapper/FriendMapper.java
│   │   └── entity/FriendLink.java
│   ├── anime/                         # 番剧推荐模块
│   │   ├── controller/AnimeController.java
│   │   ├── service/AnimeService.java
│   │   ├── mapper/AnimeMapper.java
│   │   └── entity/AnimeRecommend.java
│   ├── gallery/                       # 图库模块
│   │   ├── controller/GalleryController.java
│   │   ├── service/GalleryService.java
│   │   ├── mapper/GalleryMapper.java
│   │   └── entity/ImageGallery.java
│   └── config/                        # 站点设置模块
│       ├── controller/ConfigController.java
│       ├── service/ConfigService.java
│       ├── mapper/ConfigMapper.java
│       └── entity/SiteConfig.java
└── resources/
    ├── application.yml                # 主配置文件
    ├── application-prod.yml           # 生产环境配置
    └── db/
        └── init.sql                   # 初始化建表SQL
```

---

## 三、API接口设计

所有接口统一前缀 `/api`，响应格式统一：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

分页响应格式：

```json
{
  "code": 200,
  "msg": "ok",
  "data": {
    "records": [],
    "total": 100,
    "current": 1,
    "size": 10
  }
}
```

### 3.1 公开接口（无需登录）

#### 文章

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/articles | 文章列表（分页，支持 ?tag=xxx 筛选 & ?keyword=xxx 搜索） |
| GET | /api/articles/{id} | 文章详情（Markdown原文，前端渲染） |
| GET | /api/articles/{id}/prev | 上一篇文章 |
| GET | /api/articles/{id}/next | 下一篇文章 |
| GET | /api/articles/hot | 热门文章 Top5 |

#### 标签

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/tags | 所有标签列表 |

#### 评论

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/articles/{id}/comments | 某篇文章的评论（嵌套结构返回） |
| POST | /api/comments | 提交评论（昵称、邮箱、内容、父评论ID可选） |

#### 友链

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/friends | 友链列表 |

#### 番剧推荐

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/anime | 番剧推荐列表（按评分降序） |

#### 图库

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/gallery | 图片列表（分页，支持 ?category=xxx 分类筛选） |

#### 站点配置

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/config/site | 获取站点基础信息（标题、主题色、关于我等） |

#### RSS

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/rss | RSS订阅源（输出XML格式） |

---

### 3.2 管理接口（需要登录，携带JWT Token）

> 请求头: `Authorization: Bearer <token>`

#### 认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/login | 登录（用户名 + 密码，返回JWT Token） |

#### 文章管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/articles | 新建文章 |
| PUT | /api/admin/articles/{id} | 编辑文章 |
| DELETE | /api/admin/articles/{id} | 删除文章 |

#### 标签管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/tags | 新建标签 |
| PUT | /api/admin/tags/{id} | 编辑标签 |
| DELETE | /api/admin/tags/{id} | 删除标签 |

#### 评论管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/admin/comments | 所有评论列表（带待审核标记） |
| PUT | /api/admin/comments/{id}/approve | 审核通过评论 |
| DELETE | /api/admin/comments/{id} | 删除评论 |

#### 友链管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/friends | 添加友链 |
| PUT | /api/admin/friends/{id} | 编辑友链 |
| DELETE | /api/admin/friends/{id} | 删除友链 |

#### 番剧管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/anime | 添加番剧推荐 |
| PUT | /api/admin/anime/{id} | 编辑番剧推荐 |
| DELETE | /api/admin/anime/{id} | 删除番剧推荐 |

#### 图库管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/gallery | 上传图片 |
| PUT | /api/admin/gallery/{id} | 编辑图片信息 |
| DELETE | /api/admin/gallery/{id} | 删除图片 |

#### 站点设置

| 方法 | 路径 | 说明 |
|------|------|------|
| PUT | /api/admin/config/site | 更新站点设置 |

#### 文件上传

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/upload | 上传图片文件（返回URL） |

---

## 四、数据库设计

### 9张表完整结构

#### user（用户表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(255) | 密码（BCrypt加密） |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(500) | 头像URL |
| create_time | DATETIME | 创建时间 |

> 只有一条用户数据（博主自己），init.sql中直接插入初始账号。

#### article（文章表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(200) | 标题 |
| summary | VARCHAR(500) | 摘要 |
| content | LONGTEXT | Markdown正文 |
| cover_image | VARCHAR(500) | 封面图URL |
| view_count | INT | 浏览量，默认0 |
| is_published | TINYINT | 是否发布，0草稿/1已发布 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### tag（标签表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(50) | 标签名 |
| color | VARCHAR(20) | 标签颜色（十六进制，如 #FF6B9D） |
| create_time | DATETIME | 创建时间 |

#### article_tag（文章-标签关联表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| article_id | BIGINT | 文章ID（外键） |
| tag_id | BIGINT | 标签ID（外键） |

#### comment（评论表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| article_id | BIGINT | 所属文章ID（外键） |
| parent_id | BIGINT | 父评论ID，NULL表示顶级评论 |
| nickname | VARCHAR(50) | 评论者昵称 |
| email | VARCHAR(100) | 评论者邮箱 |
| content | TEXT | 评论内容 |
| is_approved | TINYINT | 是否通过审核，默认0待审核 |
| create_time | DATETIME | 创建时间 |

#### friend_link（友链表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| site_name | VARCHAR(100) | 站点名称 |
| url | VARCHAR(500) | 站点URL |
| description | VARCHAR(300) | 描述 |
| avatar | VARCHAR(500) | 头像URL（可选） |
| sort_order | INT | 排序序号，越小越靠前 |
| create_time | DATETIME | 创建时间 |

#### anime_recommend（番剧推荐表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(100) | 番剧名称 |
| cover_image | VARCHAR(500) | 封面图URL |
| rating | DECIMAL(2,1) | 评分（0.0 - 10.0） |
| comment | TEXT | 推荐感想 |
| status | VARCHAR(20) | 观看状态：WANT_TO_WATCH / WATCHING / WATCHED |
| create_time | DATETIME | 创建时间 |

#### image_gallery（图库表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| image_url | VARCHAR(500) | 图片URL |
| category | VARCHAR(50) | 分类（如：插画 / 壁纸 / 截图） |
| description | VARCHAR(300) | 图片描述（可选） |
| create_time | DATETIME | 创建时间 |

#### site_config（站点设置表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，固定值 1 |
| blog_title | VARCHAR(200) | 博客标题 |
| blog_subtitle | VARCHAR(300) | 副标题 |
| about_me | LONGTEXT | 关于我（Markdown） |
| avatar_url | VARCHAR(500) | 博主头像URL |
| social_links | TEXT | 社交链接（JSON格式） |
| theme_color | VARCHAR(20) | 主题色（如 #FF6B9D） |
| dark_mode | TINYINT | 默认是否暗黑模式 |

> 只有一行数据，id固定为1。init.sql初始化时插入默认值。

---

## 五、权限控制

采用 JWT 无状态认证，流程如下：

```
登录请求（用户名+密码）
    │
    ▼
后端校验成功
    │
    ▼
返回JWT Token（有效期7天）
    │
    ▼
前端存储到 localStorage
    │
    ▼
后续管理请求带上 Authorization: Bearer <token>
    │
    ▼
Spring Security 拦截器校验 Token 有效性
```

- Token 同时存入 Redis（key: `token:用户ID`，value: token，过期: 7天），方便后续可强制登出
- 公开接口无需 Token，直接放行
- `/api/admin/**` 路径需要携带有效 Token

---

## 六、缓存策略

使用 Redis 减少数据库压力：

| 缓存对象 | Key格式 | 过期时间 | 更新策略 |
|----------|---------|----------|----------|
| 热门文章 | hot:articles | 30分钟 | 发布/编辑文章时清除 |
| 站点配置 | site:config | 1小时 | 更新设置时清除 |
| 标签列表 | tag:list | 1小时 | 增删标签时清除 |
| 友链列表 | friend:list | 1小时 | 增删友链时清除 |

---

## 七、部署配置

### docker-compose.yml 中后端相关服务

```yaml
services:
  blog-backend:
    build: ./blog-backend
    container_name: blog-backend
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
    environment:
      SPRING_PROFILES_ACTIVE: prod
    volumes:
      - ./blog-backend/uploads:/app/uploads   # 上传的图片持久化

  mysql:
    image: mysql:8.0
    container_name: blog-mysql
    environment:
      MYSQL_ROOT_PASSWORD: 你的密码
      MYSQL_DATABASE: blog
    volumes:
      - mysql-data:/var/lib/mysql
      - ./blog-backend/src/main/resources/db/init.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"

  redis:
    image: redis:7-alpine
    container_name: blog-redis
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data

volumes:
  mysql-data:
  redis-data:
```

### 后端 Dockerfile

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 八、测试策略

| 层级 | 工具 | 覆盖目标 |
|------|------|----------|
| Service层 | JUnit 5 + Mockito | 核心业务逻辑、边界条件 |
| Controller层 | MockMvc | 接口参数校验、权限拦截 |

目标：核心模块 Service 层覆盖率达到70%以上。不需要追求100%，重点覆盖文章CRUD、评论审核、登录认证等关键路径。

---

## 九、开发环境准备清单

1. JDK 17（本地调试用，Docker中已包含）
2. Maven 3.9+
3. IDEA（JetBrains学生免费）或 VS Code
4. Docker Desktop（跑MySQL和Redis）
5. Postman 或 Apifox（调试API用，可选）

本地开发时只需要启动 MySQL 和 Redis 两个 Docker 容器，后端直接用 IDEA 运行，方便断点调试。完整 docker-compose 在部署时才用。
