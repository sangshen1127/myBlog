# 二次元个人博客 -- 前端设计文档

## 一、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4+ | 前端框架（Composition API + `<script setup>`） |
| Vite | 5.x | 构建工具，开发服务器 |
| Vue Router | 4.x | 前端路由 |
| Pinia | 2.x | 状态管理 |
| Axios | 1.7+ | HTTP请求库 |
| TailwindCSS | 3.4+ | 原子化CSS框架 |
| Markdown-it | 14.x | Markdown渲染 |
| highlight.js | 11.x | 代码块语法高亮 |
| dayjs | 1.11.x | 日期处理（轻量，2KB） |
| v-viewer | 3.x | 图片查看器（图库点击放大） |

---

## 二、项目结构

```
blog-frontend/
├── index.html
├── vite.config.js
├── tailwind.config.js
├── package.json
├── public/
│   └── favicon.ico
└── src/
    ├── main.js                        # 入口：注册Vue、Router、Pinia
    ├── App.vue                        # 根组件
    ├── router/
    │   └── index.js                   # 路由配置
    ├── stores/
    │   ├── app.js                     # 全局状态：站点配置、主题色、暗黑模式
    │   └── user.js                    # 用户状态：登录Token、用户信息
    ├── api/
    │   ├── request.js                 # Axios实例封装（拦截器、统一错误处理）
    │   ├── article.js                 # 文章相关API
    │   ├── comment.js                 # 评论相关API
    │   ├── tag.js                     # 标签相关API
    │   ├── friend.js                  # 友链相关API
    │   ├── anime.js                   # 番剧相关API
    │   ├── gallery.js                 # 图库相关API
    │   ├── config.js                  # 站点配置相关API
    │   └── auth.js                    # 登录相关API
    ├── components/
    │   ├── layout/                    # 布局组件
    │   │   ├── BlogHeader.vue         #   顶部导航栏
    │   │   ├── BlogFooter.vue         #   底部信息栏
    │   │   ├── BlogSidebar.vue        #   侧边栏（个人信息卡 + 标签云）
    │   │   └── AdminLayout.vue        #   后台管理布局（左侧菜单 + 右侧内容）
    │   ├── common/                    # 通用组件
    │   │   ├── ArticleCard.vue        #   文章卡片（首页列表用）
    │   │   ├── CommentItem.vue        #   单条评论（递归渲染嵌套回复）
    │   │   ├── Pagination.vue         #   分页器
    │   │   ├── TagBadge.vue           #   标签徽章
    │   │   ├── Loading.vue            #   加载动画（二次元风格小动画）
    │   │   ├── EmptyState.vue         #   空数据占位图
    │   │   ├── BackToTop.vue          #   回到顶部按钮
    │   │   └── MarkdownRenderer.vue   #   Markdown渲染组件
    │   └── home/                      # 首页专属组件
    │       ├── BannerCarousel.vue     #   首页Banner轮播
    │       └── HotArticles.vue        #   热门文章侧栏
    └── views/                         # 页面视图
        ├── Home.vue                   #   首页
        ├── PostDetail.vue             #   文章详情页
        ├── Tags.vue                   #   标签云页
        ├── Gallery.vue                #   图片画廊页
        ├── Anime.vue                  #   番剧推荐页
        ├── Friends.vue                #   友情链接页
        ├── About.vue                  #   关于我页
        ├── Search.vue                 #   搜索结果页
        └── admin/                     #   后台管理页
            ├── Login.vue              #     登录页
            ├── Dashboard.vue          #     管理首页（概览）
            ├── ArticleEditor.vue      #     文章编辑器（新建/编辑）
            ├── ArticleList.vue        #     文章列表管理
            ├── CommentManage.vue      #     评论审核管理
            ├── GalleryManage.vue      #     图库上传管理
            ├── AnimeManage.vue        #     番剧管理
            ├── FriendManage.vue       #     友链管理
            └── SiteSettings.vue       #     站点设置
```

---

## 三、路由设计

```javascript
const routes = [
  // === 公开页面 ===
  { path: '/',              component: Home,          meta: { title: '首页' } },
  { path: '/post/:id',     component: PostDetail,    meta: { title: '文章详情' } },
  { path: '/tags',          component: Tags,          meta: { title: '标签云' } },
  { path: '/gallery',       component: Gallery,       meta: { title: '图库' } },
  { path: '/anime',         component: Anime,         meta: { title: '番剧推荐' } },
  { path: '/friends',       component: Friends,       meta: { title: '友链' } },
  { path: '/about',         component: About,         meta: { title: '关于我' } },
  { path: '/search',        component: Search,        meta: { title: '搜索' } },

  // === 后台管理（嵌套路由，共用 AdminLayout） ===
  { path: '/admin/login',   component: Login,         meta: { title: '登录' } },
  {
    path: '/admin',
    component: AdminLayout,        // 左侧菜单 + 右侧内容区
    meta: { requiresAuth: true },
    children: [
      { path: '',                component: Dashboard },
      { path: 'articles',       component: ArticleList },
      { path: 'articles/new',   component: ArticleEditor },
      { path: 'articles/:id/edit', component: ArticleEditor },
      { path: 'comments',       component: CommentManage },
      { path: 'gallery',        component: GalleryManage },
      { path: 'anime',          component: AnimeManage },
      { path: 'friends',        component: FriendManage },
      { path: 'settings',       component: SiteSettings },
    ]
  },
];
```

路由守卫逻辑：访问 `/admin/*`（除 `/admin/login`）时，检查 Pinia 中是否有 Token。无 Token 则跳转登录页。

---

## 四、组件树（核心页面）

### 首页 (Home.vue)
```
Home
├── BannerCarousel          // 顶部轮播Banner（3-5张精选文章封面）
├── BlogHeader              // 导航栏
├── <main>
│   ├── <div.article-list>  // 文章列表
│   │   └── ArticleCard × N  //    每篇文章一张卡片（封面、标题、摘要、标签、日期）
│   └── Pagination           // 底部分页
├── BlogSidebar             // 右侧边栏
│   ├── 个人名片（头像、昵称、简介、社交图标）
│   ├── 热门文章 Top5
│   └── 标签云
└── BlogFooter              // 底部版权信息
```

### 文章详情 (PostDetail.vue)
```
PostDetail
├── BlogHeader
├── <main>
│   ├── 文章标题 + 元信息（日期、标签、浏览量）
│   ├── MarkdownRenderer    // 正文渲染（支持代码高亮、图片懒加载）
│   ├── 上一篇 / 下一篇导航
│   └── 评论区
│       ├── CommentItem × N  // 递归嵌套，两层回复结构
│       └── 评论提交表单（昵称、邮箱、内容）
├── BlogSidebar
└── BlogFooter
```

### 后台管理布局 (AdminLayout)
```
AdminLayout
├── 左侧菜单栏
│   ├── 仪表盘
│   ├── 文章管理
│   ├── 评论管理
│   ├── 图库管理
│   ├── 番剧管理
│   ├── 友链管理
│   └── 站点设置
└── 右侧内容区（<router-view> 渲染子路由页面）
```

---

## 五、状态管理 (Pinia)

### appStore（全局应用状态）
```javascript
// stores/app.js
{
  siteConfig: {          // 站点配置（从 /api/config/site 获取）
    blogTitle: '',
    blogSubtitle: '',
    themeColor: '#FF6B9D',
    darkMode: false,
  },
  isDark: false,         // 当前是否为暗黑模式（基于 siteConfig 初始化）
}
// actions: fetchSiteConfig()
```

### userStore（用户状态）
```javascript
// stores/user.js
{
  token: '',             // JWT Token（localStorage持久化）
  user: null,            // 用户信息
}
// actions: login(), logout()
// getters: isLoggedIn()
```

---

## 六、视觉风格设计

### 色彩方案

| 用途 | 亮色模式 | 暗黑模式 |
|------|---------|---------|
| 主色（按钮、强调文字） | `#FF6B9D` 粉色 | `#FF8EB8` 浅粉 |
| 背景色 | `#FFF5F7` 淡粉白 | `#1A1A2E` 深紫黑 |
| 卡片背景 | `#FFFFFF` 白色 | `#252540` 深紫灰 |
| 文字色 | `#333333` 深灰 | `#E8E8E8` 浅灰 |
| 次要文字 | `#888888` | `#999999` |

### 字体

```css
body {
  font-family: 'Noto Sans SC', 'PingFang SC', sans-serif;
}
/* 日文装饰文字使用 */
.jp-deco {
  font-family: 'M PLUS Rounded 1c', 'Noto Sans JP', sans-serif;
}
```

### 圆角和阴影

- 卡片圆角：`12px`（比常规的8px更圆润，符合萌系风格）
- 按钮圆角：`9999px`（胶囊形）
- 标签圆角：`20px`（药片形）
- 卡片阴影：柔和的粉色阴影 `box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1)`

### 动效

- 页面切换：轻微淡入 `opacity + translateY(10px -> 0)`
- 卡片hover：上浮 `translateY(-2px)` + 阴影加深
- 加载动画：跳动的粉色小球或小动物表情（如跳动的猫咪）
- 回到顶部按钮：平滑滚动 + 弹出动画

### 二次元装饰元素

- 导航栏后方可配置一个Q版看板娘/二次元角色头像
- 页脚使用日文假名装饰文字（例：`つ ぶ や き`）
- 空状态占位使用萌系插图
- 可选：雪 / 樱花飘落粒子特效（Canvas实现，可在后台开关）
- 代码块使用 Terminal 风格配色

---

## 七、关键交互说明

### 文章编辑器（后台）
- 使用 Markdown 编辑器（推荐 simplemde 或直接用 textarea + 实时预览）
- 封面图从图库选择或直接上传
- 底部「保存草稿」和「发布」两个按钮

### 评论系统
- 访客填写昵称 + 邮箱 + 内容即可提交
- 支持回复某条评论（点击回复按钮，在该评论下方展开输入框）
- 新评论默认待审核，审核通过后显示（后台可见"待审核"标记）

### 图片画廊
- 瀑布流布局（CSS columns 或 grid）
- 点击图片弹出 lightbox 查看大图
- 后台可拖拽上传或选择文件上传

### 搜索
- 顶部导航栏放置搜索框
- 提交后跳转 `/search?keyword=xxx` 页面
- 搜索结果高亮关键词

### 暗黑/亮色切换
- 导航栏放置切换按钮（太阳/月亮图标）
- 切换后写入 localStorage 记住偏好
- 使用 Tailwind 的 `dark:` 前缀 + 根元素 `class="dark"` 实现

---

## 八、构建与部署

### Nginx 配置（关键部分）

```nginx
server {
    listen 80;
    server_name 你的域名;

    # 前端静态资源
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;  # SPA路由回退
    }

    # API代理到后端
    location /api/ {
        proxy_pass http://blog-backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### docker-compose.yml 前端部分

```yaml
  blog-frontend:
    build: ./blog-frontend
    container_name: blog-frontend
    ports:
      - "80:80"
    depends_on:
      - blog-backend
```

### 前端 Dockerfile

```dockerfile
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json .
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

---

## 九、完整的 docker-compose.yml

```yaml
version: '3.8'

services:
  blog-frontend:
    build: ./blog-frontend
    container_name: blog-frontend
    ports:
      - "80:80"
    depends_on:
      - blog-backend
    restart: always

  blog-backend:
    build: ./blog-backend
    container_name: blog-backend
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_started
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/blog?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      SPRING_DATA_REDIS_HOST: redis
    volumes:
      - uploads:/app/uploads
    restart: always

  mysql:
    image: mysql:8.0
    container_name: blog-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: blog
    volumes:
      - mysql-data:/var/lib/mysql
      - ./blog-backend/src/main/resources/db/init.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10
    restart: always

  redis:
    image: redis:7-alpine
    container_name: blog-redis
    volumes:
      - redis-data:/data
    restart: always

volumes:
  mysql-data:
  redis-data:
  uploads:
```

---

## 十、部署到阿里云服务器的完整步骤

### 前置条件
1. 注册阿里云账号，购买 ECS 云服务器（学生优惠，2核2G，CentOS 7.9 或 Ubuntu 22.04）
2. 购买域名（可选），在阿里云控制台做 DNS 解析到服务器 IP
3. 服务器安全组开放 80（HTTP）、443（HTTPS，后续）、22（SSH）端口

### 部署步骤

```bash
# 1. 连接到服务器
ssh root@你的服务器IP

# 2. 安装 Docker 和 Docker Compose（官方一键脚本）
curl -fsSL https://get.docker.com | bash
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 3. 上传项目文件到服务器（在本地电脑执行）
scp -r ./blog-frontend ./blog-backend ./docker-compose.yml root@服务器IP:/home/blog/

# 4. 回到服务器，启动所有服务
cd /home/blog
export MYSQL_ROOT_PASSWORD=你的密码
docker-compose up -d

# 5. 检查运行状态
docker-compose ps
```

完成！打开浏览器访问 `http://你的服务器IP` 就能看到博客了。

---

## 十一、本地开发流程

日常开发时不需要启动完整的 docker-compose，只用 Docker 跑数据库和服务依赖：

```bash
# 启动数据库依赖
docker run -d --name blog-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=123456 -e MYSQL_DATABASE=blog mysql:8.0
docker run -d --name blog-redis -p 6379:6379 redis:7-alpine

# 后端：IDEA中直接运行 BlogApplication.java
# 前端：npm run dev，访问 http://localhost:5173
```

开发时的跨域问题已在后端 `WebConfig.java` 中配置好 CORS，允许 `localhost:5173` 的请求。
