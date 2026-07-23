-- ===================================================
-- 二次元博客 - 数据库初始化脚本
-- MySQL 8.0
-- ===================================================

CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE blog;

-- 用户表（博主账号）
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 默认管理员账号由 DataInitializer 首次启动时自动创建 (admin / admin123)
-- 无需手动插入，密码使用 BCrypt 动态加密

-- 文章表
CREATE TABLE IF NOT EXISTS `article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `content` LONGTEXT NOT NULL COMMENT 'Markdown正文',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图URL',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `is_published` TINYINT NOT NULL DEFAULT 0 COMMENT '是否发布: 0草稿/1已发布',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_is_published` (`is_published`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 标签表
CREATE TABLE IF NOT EXISTS `tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(50) NOT NULL COMMENT '标签名',
    `color` VARCHAR(20) DEFAULT '#FF6B9D' COMMENT '标签颜色',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 文章-标签关联表
CREATE TABLE IF NOT EXISTS `article_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_tag` (`article_id`, `tag_id`),
    KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `article_id` BIGINT NOT NULL COMMENT '所属文章ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID(NULL=顶级评论)',
    `nickname` VARCHAR(50) NOT NULL COMMENT '评论者昵称',
    `email` VARCHAR(100) NOT NULL COMMENT '评论者邮箱',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `is_approved` TINYINT NOT NULL DEFAULT 0 COMMENT '是否审核通过: 0待审核/1已通过',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 友链表
CREATE TABLE IF NOT EXISTS `friend_link` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `site_name` VARCHAR(100) NOT NULL COMMENT '站点名称',
    `url` VARCHAR(500) NOT NULL COMMENT '站点URL',
    `description` VARCHAR(300) DEFAULT NULL COMMENT '描述',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='友链表';

-- 番剧推荐表
CREATE TABLE IF NOT EXISTS `anime_recommend` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title` VARCHAR(100) NOT NULL COMMENT '番剧名称',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图URL',
    `rating` DECIMAL(2,1) DEFAULT NULL COMMENT '评分(0.0-10.0)',
    `comment` TEXT DEFAULT NULL COMMENT '推荐感想',
    `status` VARCHAR(20) NOT NULL DEFAULT 'WATCHED' COMMENT '观看状态: WANT_TO_WATCH/WATCHING/WATCHED',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='番剧推荐表';

-- 图库表
CREATE TABLE IF NOT EXISTS `image_gallery` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类(插画/壁纸/截图)',
    `description` VARCHAR(300) DEFAULT NULL COMMENT '图片描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图库表';

-- 留言弹幕表
CREATE TABLE IF NOT EXISTS `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `nickname` VARCHAR(50) NOT NULL COMMENT '留言者昵称',
    `content` VARCHAR(200) NOT NULL COMMENT '留言内容',
    `is_approved` TINYINT NOT NULL DEFAULT 0 COMMENT '是否审核通过: 0待审核/1已通过',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_is_approved` (`is_approved`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言弹幕表';

-- 站点设置表（只有一行数据）
CREATE TABLE IF NOT EXISTS `site_config` (
    `id` BIGINT NOT NULL DEFAULT 1 COMMENT '主键，固定为1',
    `blog_title` VARCHAR(200) NOT NULL DEFAULT 'My Anime Blog' COMMENT '博客标题',
    `blog_subtitle` VARCHAR(300) DEFAULT '分享二次元的美好' COMMENT '副标题',
    `about_me` LONGTEXT DEFAULT NULL COMMENT '关于我(Markdown)',
    `avatar_url` VARCHAR(500) DEFAULT NULL COMMENT '博主头像URL',
    `social_links` TEXT DEFAULT NULL COMMENT '社交链接(JSON)',
    `theme_color` VARCHAR(20) NOT NULL DEFAULT '#FF6B9D' COMMENT '主题色',
    `dark_mode` TINYINT NOT NULL DEFAULT 0 COMMENT '默认暗黑模式: 0关/1开',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点设置表';

-- 插入默认站点配置
INSERT INTO `site_config` (`id`, `blog_title`, `blog_subtitle`, `about_me`, `theme_color`) VALUES
(1, 'My Anime Blog', '分享二次元的美好', '## 关于我\n\n欢迎来到我的小站！这里记录我的二次元生活。', '#FF6B9D')
ON DUPLICATE KEY UPDATE `id` = `id`;
