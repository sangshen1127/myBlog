package com.blog.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.module.config.entity.SiteConfig;
import com.blog.module.config.mapper.SiteConfigMapper;
import com.blog.module.gallery.entity.ImageGallery;
import com.blog.module.gallery.mapper.ImageGalleryMapper;
import com.blog.module.user.entity.User;
import com.blog.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化 - 首次启动时创建默认数据，每次启动修复可能被 Windows cmd 编码破坏的中文数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final SiteConfigMapper siteConfigMapper;
    private final ImageGalleryMapper imageGalleryMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void run(String... args) {
        // 1. 创建/更新管理员账号
        User adminUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin"));
        User sangshenUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "sangshen"));

        if (adminUser != null) {
            // 旧 admin 账号 → 改为 sangshen
            adminUser.setUsername("sangshen");
            adminUser.setPassword(passwordEncoder.encode("sangshen1127"));
            adminUser.setNickname("博主");
            userMapper.updateById(adminUser);
            log.info("管理员账号已升级: admin → sangshen / sangshen1127");
        } else if (sangshenUser == null) {
            // 全新创建
            User user = new User();
            user.setUsername("sangshen");
            user.setPassword(passwordEncoder.encode("sangshen1127"));
            user.setNickname("博主");
            userMapper.insert(user);
            log.info("默认管理员账号已创建: sangshen / sangshen1127");
        }

        // 2. 初始化站点配置（只在第一次创建时设置，之后不覆盖——避免覆盖用户在后台的修改）
        SiteConfig config = siteConfigMapper.selectById(1L);
        if (config == null) {
            config = new SiteConfig();
            config.setId(1L);
            config.setBlogTitle("次元大桑树");
            config.setBlogSubtitle("分享二次元的美好");
            config.setAboutMe("## 关于我\n\n欢迎来到我的小站！这里记录我的二次元生活。");
            config.setThemeColor("#FF6B9D");
            config.setSocialLinks("[]");
            config.setAvatarUrl("/uploads/tuoliya.png");
            siteConfigMapper.insert(config);
            log.info("默认站点配置已创建");
        }

        // 3. 清除 Redis 旧格式缓存，防止 LinkedHashMap 反序列化报错
        redisTemplate.delete("site:config");
        redisTemplate.delete("hot:articles");
        redisTemplate.delete("tag:list");
        redisTemplate.delete("friend:list");
        log.info("Redis 旧缓存已清除");

        // 4. 初始化图库（只添加一次）
        Long galleryCount = imageGalleryMapper.selectCount(null);
        if (galleryCount == 0) {
            ImageGallery img1 = new ImageGallery();
            img1.setImageUrl("/uploads/tuoliya.png");
            img1.setCategory("插画");
            img1.setDescription("蓝发少女");
            imageGalleryMapper.insert(img1);

            ImageGallery img2 = new ImageGallery();
            img2.setImageUrl("/uploads/anime-girl.png");
            img2.setCategory("插画");
            img2.setDescription("粉发少女");
            imageGalleryMapper.insert(img2);

            log.info("默认图库图片已添加");
        }
    }
}
