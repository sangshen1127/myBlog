# 博客部署指南（从零开始，适合大一新生）

这份指南会带你一步步把博客部署到阿里云服务器上，让全世界的人都能访问。即使你从未接触过服务器也没关系，跟着走就行。

---

## 前置准备

你需要准备：

- 一台能上网的电脑（你已经有了）
- 一个支付宝账号（认证阿里云用）
- 大约 **60-100 元**（阿里云学生优惠，一年服务器费用）
- 项目代码（你已经有了，在 `D:\vibe Coding` 文件夹下）

---

## 第一步：购买阿里云服务器

### 1.1 注册阿里云

打开 https://www.aliyun.com/ ，点右上角"免费注册"，用手机号注册一个账号。注册完需要**实名认证**（上传身份证正反面，几分钟就审核通过）。

### 1.2 购买学生云服务器

搜索"**阿里云学生优惠**"或打开 https://www.aliyun.com/act/student/

找到 ECS 云服务器（学生特惠），配置选择：

| 配置项 | 选择 |
|--------|------|
| CPU | 2核 |
| 内存 | 2GB |
| 系统盘 | 40GB（够用了） |
| 操作系统 | **Ubuntu 22.04**（选这个，教程基于它） |
| 带宽 | 1Mbps 或 3Mbps（1M 够个人博客用） |
| 购买时长 | 1年 |

价格大约 60-100 元/年。点购买，付钱。

### 1.3 获取服务器 IP 和密码

购买完成后，进入阿里云控制台 → 云服务器 ECS → 实例。

你会看到一台服务器，上面有：
- **公网 IP**（比如 `47.xxx.xxx.xxx`）—— 记下来，这是别人访问你网站的地址
- 如果忘了设置密码，点"重置实例密码"设置一个

---

## 第二步：连接服务器

### 2.1 安装 SSH 工具（在你自己电脑上）

Windows 10/11 自带 SSH，不需要额外安装。直接：

按 `Win + R`，输入 `cmd`，回车。在黑色窗口里敲：

```bash
ssh root@你的服务器IP
```

比如 `ssh root@47.123.45.67`。

如果出现"Are you sure you want to continue connecting?"，输入 `yes` 回车。

然后输入第一步设置的那个密码（输入时不显示，这是正常的），回车。

出现 `Welcome to Ubuntu` 之类的字，说明登录成功了。

---

## 第三步：在服务器上安装 Docker

### 3.1 一键安装 Docker

登录服务器后，依次敲下面这些命令（一行行敲，每行回车）：

```bash
# 更新系统包列表
apt update

# 安装 Docker（官方一键脚本）
curl -fsSL https://get.docker.com | bash

# 安装 Docker Compose
curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
chmod +x /usr/local/bin/docker-compose

# 验证安装
docker --version
docker-compose --version
```

如果最后两行显示版本号，说明装好了。

---

## 第四步：上传项目到服务器

### 4.1 回到你自己电脑，打开命令提示符

按 `Win + R` → 输入 `cmd` → 回车。

### 4.2 上传 blog-backend 文件夹

```bash
scp -r "D:\vibe Coding\blog-backend" root@你的服务器IP:/home/blog/
```

### 4.3 上传 blog-frontend 文件夹

```bash
scp -r "D:\vibe Coding\blog-frontend" root@你的服务器IP:/home/blog/
```

### 4.4 上传 docker-compose.yml

```bash
scp "D:\vibe Coding\docker-compose.yml" root@你的服务器IP:/home/blog/
```

上传过程中会看到文件传输进度条。**这三步可能比较慢**（几分钟到十几分钟），取决于你的网速。耐心等。

---

## 第五步：启动你的博客

### 5.1 回到服务器终端，进入项目目录

```bash
cd /home/blog
ls
```

你应该看到三个东西：`blog-backend`、`blog-frontend`、`docker-compose.yml`

### 5.2 设置数据库密码并启动

```bash
export MYSQL_ROOT_PASSWORD=你的数据库密码
docker-compose up -d
```

密码你自己随便设，比如 `MyBlog123!`，记住它。

这个命令会：
1. 自动下载 MySQL 镜像
2. 自动下载 Redis 镜像
3. 自动构建 Java 后端（编译打包）
4. 自动构建 Vue 前端（编译打包 + Nginx）
5. 全部启动

**第一次构建需要 5-15 分钟**，因为它要从零开始下载依赖、编译代码。耐心等。

### 5.3 查看是否启动成功

```bash
docker-compose ps
```

你应该看到 4 个服务都是 `Up` 状态：

```
NAME              STATUS
blog-frontend     Up
blog-backend      Up
blog-mysql        Up (healthy)
blog-redis        Up
```

---

## 第六步：开放服务器端口

### 6.1 在阿里云控制台操作

1. 打开阿里云控制台 → 云服务器 ECS → 实例
2. 点击你的服务器实例 ID
3. 点击"**安全组**"标签
4. 点击"**配置规则**"
5. 点"**入方向**" → "**添加安全组规则**"

添加两条规则：

| 端口 | 协议 | 授权对象 | 说明 |
|------|------|----------|------|
| 80 | TCP | 0.0.0.0/0 | 网站访问 |
| 443 | TCP | 0.0.0.0/0 | HTTPS（以后用） |

> **重要：不要开放 3306（MySQL）、6379（Redis）、8080（后端）端口！** 这些是你内部用的，开放出去有安全风险。

### 6.2 验证

打开你的浏览器，访问：

```
http://你的服务器IP
```

比如 `http://47.123.45.67`

你应该能看到"**次元大桑树**"博客首页了！🎉

---

## 第七步（可选）：绑定自己的域名

### 7.1 购买域名

在阿里云搜索"域名注册"，挑一个喜欢的名字（比如 `xxx.com`），一般几十块钱一年。

### 7.2 设置域名解析

1. 阿里云控制台 → 域名
2. 找到你买的域名 → 点"解析"
3. 添加两条记录：

| 记录类型 | 主机记录 | 记录值 |
|----------|----------|--------|
| A | @ | 你的服务器IP |
| A | www | 你的服务器IP |

等几分钟生效后，用你的域名就能访问博客了。

---

## 后续维护

### 更新博客代码

以后你改了代码想更新到服务器：

```bash
# 在你自己电脑上，重新上传（在 D: 盘下操作）
scp -r "D:\vibe Coding\blog-backend" root@服务器IP:/home/blog/
scp -r "D:\vibe Coding\blog-frontend" root@服务器IP:/home/blog/

# 然后登录服务器，重新构建并启动
ssh root@服务器IP
cd /home/blog
docker-compose down
docker-compose up -d --build
```

### 查看日志

如果网站出问题，登录服务器查看日志：

```bash
cd /home/blog
docker-compose logs backend    # 看后端日志
docker-compose logs frontend   # 看前端日志
```

### 重启服务器

如果服务器重启了，Docker 容器会自动启动（配置了 `restart: always`），但也可以手动：

```bash
cd /home/blog
docker-compose up -d
```

---

## 常见问题排查

### 网站打不开/502 错误

可能是后端没启动成功。查看后端日志：

```bash
cd /home/blog
docker-compose logs backend
```

### 文章和图片不见了

数据存在 MySQL 的 Docker volume 里，重启不会丢失。但如果执行了 `docker-compose down -v`（带 `-v` 参数），数据会永久删除。

### 上传图片 413 错误

在服务器上修改 Nginx 配置，加大上传限制。不过本项目已内置了这个配置，通常不需要改。

### 服务器磁盘满了

```bash
# 清理不用的 Docker 镜像和数据
docker system prune -a
```

---

## 花费总结

| 项目 | 价格 |
|------|------|
| 阿里云 ECS 学生机 2核2G 1年 | ~60-100 元 |
| 域名（可选） | ~30-60 元/年 |
| **合计** | **~100-160 元/年** |

---

恭喜你，现在你有了一个能对外访问的个人博客了。如果部署过程中遇到任何报错，把错误信息发给我，我会帮你解决。
