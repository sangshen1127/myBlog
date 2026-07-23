package com.blog.module.article.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.module.article.entity.Article;
import com.blog.module.article.mapper.ArticleMapper;
import com.blog.module.tag.entity.ArticleTag;
import com.blog.module.tag.entity.Tag;
import com.blog.module.tag.mapper.ArticleTagMapper;
import com.blog.module.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 文章 Service — 文章相关的所有业务逻辑都在这里
 *
 * ========== 三层架构中的"业务层" ==========
 * Controller → 接收 HTTP 请求，调 Service
 * Service    → 做业务逻辑（校验、计算、调用 Mapper 查数据库）
 * Mapper     → 执行数据库操作
 *
 * Controller 很薄（只做转发），Service 很厚（核心逻辑都在这里）。
 * 这是好的设计：以后要换成微信小程序或命令行界面，Controller 换掉就行，Service 不用动。
 *
 * ========== @Transactional 是什么？ ==========
 * 事务注解。标记的方法内的所有数据库操作，要么全部成功，要么全部回滚。
 * 例如创建文章时：先 insert 文章 → 再 insert 标签关联。
 * 如果 insert 标签关联时出错，前面 insert 的文章也会回滚，不会产生脏数据。
 */
@Service  // 声明这是 Service 层 Bean
@RequiredArgsConstructor  // Lombok：自动生成包含 final 字段的构造方法（依赖注入用）
public class ArticleService {

    private final ArticleMapper articleMapper;
    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;
    private final RedisTemplate<String, Object> redisTemplate;  // 缓存工具（读写 Redis 用）

    /**
     * 文章列表 — 分页 + 标签筛选 + 关键词搜索
     *
     * ========== LambdaQueryWrapper 是什么？ ==========
     * MyBatis-Plus 提供的查询条件构造器，让你用 Java Lambda 表达式写 SQL 条件，而不是拼字符串：
     *   wrapper.eq(Article::getIsPublished, 1)
     *      → SQL: WHERE is_published = 1
     *   wrapper.like(Article::getTitle, keyword)
     *      → SQL: WHERE title LIKE '%keyword%'
     *   wrapper.orderByDesc(Article::getCreateTime)
     *      → SQL: ORDER BY create_time DESC
     * 好处：方法引用是编译时检查的，写错了 IDE 会报错，不会出现"拼错字段名运行时才发现"的问题。
     */
    public Page<Article> listArticles(Integer current, Integer size, String tag, String keyword) {
        // Page 对象封装分页信息：第几页、每页几条、总记录数
        Page<Article> page = new Page<>(current, size);

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getIsPublished, 1)  // 只查已发布的文章
                .orderByDesc(Article::getCreateTime);  // 最新文章排前面

        // ====== 标签筛选 ======
        // 文章和标签是"多对多"关系：一篇文章可以有多个标签，一个标签下有多篇文章
        // 中间表 article_tag 储存它们的关联关系
        if (tag != null && !tag.isBlank()) {
            // Step 1：根据 tag 名查 Tag 表，得到 tag ID
            Tag tagEntity = tagMapper.selectOne(
                    new LambdaQueryWrapper<Tag>().eq(Tag::getName, tag));
            if (tagEntity != null) {
                // Step 2：查中间表 article_tag，得到该 tag 关联的所有 article ID
                List<Long> articleIds = articleTagMapper.selectList(
                        new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getTagId, tagEntity.getId()))
                        .stream().map(ArticleTag::getArticleId).toList();
                if (articleIds.isEmpty()) {
                    return page;  // 该标签下没有文章，直接返回空分页
                }
                // Step 3：用 article ID 列表做 IN 查询
                // SQL: WHERE id IN (1, 3, 5)
                wrapper.in(Article::getId, articleIds);
            } else {
                return page;  // 标签不存在，返回空
            }
        }

        // ====== 关键词搜索 ======
        // 在标题和摘要中模糊匹配
        // SQL: WHERE (title LIKE '%keyword%' OR summary LIKE '%keyword%')
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }

        // 执行分页查询
        Page<Article> result = articleMapper.selectPage(page, wrapper);
        // 为每篇文章填充它的标签列表（因为标签关联信息在中间表，需要额外查询）
        result.getRecords().forEach(this::fillTags);

        return result;
    }

    /**
     * 文章详情 — 根据 ID 查单篇文章，同时浏览量 +1
     */
    public Article getArticleDetail(Long id) {
        Article article = articleMapper.selectById(id);
        // 文章不存在 或 是草稿 → 返回 404
        if (article == null || article.getIsPublished() != 1) {
            throw new BusinessException(404, "文章不存在");
        }
        // 浏览量 +1（注意：这里直接 update 是简单的做法，高并发场景应用 Redis 原子操作）
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
        fillTags(article);  // 填充标签列表
        return article;
    }

    /**
     * 热门文章 Top5 — 按浏览量排序，30 分钟内缓存
     *
     * ========== 缓存模式：旁路缓存（Cache-Aside）==========
     * 读：先查 Redis → 有就直接返回（命中） → 没有就查 MySQL → 结果写入 Redis（回种）
     * 写：更新 MySQL → 删除 Redis 缓存 → 下次读又会自动回种
     *
     * 为什么是"删除缓存"而不是"更新缓存"？
     * 删除更简单，无并发问题。下次读自然会重新生成。
     */
    @SuppressWarnings("unchecked")  // 压制 Redis 取出的 Object 强转 List<Article> 的警告
    public List<Article> getHotArticles() {
        // 先查 Redis 缓存（key = "hot:articles"）
        Object cached = redisTemplate.opsForValue().get("hot:articles");
        if (cached != null) {
            return (List<Article>) cached;  // 命中缓存，直接返回
        }

        // 缓存未命中 → 查数据库
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getIsPublished, 1)  // 只查已发布
                .orderByDesc(Article::getViewCount)  // 按浏览量倒序
                .last("LIMIT 5");  // 只要前 5 篇

        List<Article> articles = articleMapper.selectList(wrapper);
        // 把结果写入 Redis，设置 30 分钟过期（到期自动删除，不会占满内存）
        redisTemplate.opsForValue().set("hot:articles", articles, 30, TimeUnit.MINUTES);
        return articles;
    }

    /**
     * 上一篇文章 — 找到发布时间早于当前文章的最近一篇
     * lt = less than（小于），orderByDesc = 倒序取第一条
     */
    public Article getPrevArticle(Long id) {
        Article current = articleMapper.selectById(id);
        if (current == null) return null;
        return articleMapper.selectOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getIsPublished, 1)
                .lt(Article::getCreateTime, current.getCreateTime())  // 发布时间 < 当前文章
                .orderByDesc(Article::getCreateTime)  // 按时间倒序（取最大的那条 = 最近一篇更早的文章）
                .last("LIMIT 1"));
    }

    /**
     * 下一篇文章 — 找到发布时间晚于当前文章的最近一篇
     * gt = greater than（大于），orderByAsc = 正序取第一条
     */
    public Article getNextArticle(Long id) {
        Article current = articleMapper.selectById(id);
        if (current == null) return null;
        return articleMapper.selectOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getIsPublished, 1)
                .gt(Article::getCreateTime, current.getCreateTime())  // 发布时间 > 当前文章
                .orderByAsc(Article::getCreateTime)  // 按时间正序（取最小的那条 = 最近一篇更新的文章）
                .last("LIMIT 1"));
    }

    // ==================== 管理接口（需登录） ====================

    /**
     * 新建文章
     * @Transactional 确保：文章 insert 和 标签关联 insert 要么都成功，要么都失败
     */
    @Transactional
    public Article createArticle(Article article, List<Long> tagIds) {
        // 如果前端没传 isPublished，默认设为草稿(0)
        if (article.getIsPublished() == null) {
            article.setIsPublished(0);
        }
        // MyBatis-Plus 的 insert 会自动把生成的主键 ID 回填到 article.id 上
        articleMapper.insert(article);

        // 保存文章 ↔ 标签的关联关系（存入中间表 article_tag）
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                ArticleTag at = new ArticleTag();
                at.setArticleId(article.getId());  // insert 后已经有 ID 了
                at.setTagId(tagId);
                articleTagMapper.insert(at);
            }
        }

        clearArticleCache();  // 清缓存，让下次查询拿到最新数据
        return article;
    }

    /**
     * 编辑文章
     * 标签处理：先把旧关联全删掉，再插入新关联（先删后插策略）
     * 为什么不直接对比差异？因为标签通常很少，先删后插最简单，逻辑不易出错
     */
    @Transactional
    public Article updateArticle(Long id, Article article, List<Long> tagIds) {
        Article existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }

        article.setId(id);
        articleMapper.updateById(article);

        // 更新标签关联：先删掉旧关联，再插入新关联
        if (tagIds != null) {
            // DELETE FROM article_tag WHERE article_id = ?
            articleTagMapper.delete(
                    new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, id));
            // INSERT INTO article_tag (article_id, tag_id) VALUES (?, ?)
            for (Long tagId : tagIds) {
                ArticleTag at = new ArticleTag();
                at.setArticleId(id);
                at.setTagId(tagId);
                articleTagMapper.insert(at);
            }
        }

        clearArticleCache();
        return articleMapper.selectById(id);  // 返回更新后的完整数据
    }

    /**
     * 删除文章 — 先删关联关系，再删文章本身
     * 顺序不能反！因为有外键约束或者为了数据完整性，先删了文章但关联没删会出问题
     */
    @Transactional
    public void deleteArticle(Long id) {
        // 1. 删除该文章的所有标签关联（清理中间表）
        articleTagMapper.delete(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, id));
        // 2. 删除文章本身
        articleMapper.deleteById(id);
        clearArticleCache();
    }

    /**
     * 管理后台文章列表 — 和前台列表的区别：能看到草稿文章（不过滤 isPublished）
     */
    public Page<Article> adminListArticles(Integer current, Integer size) {
        Page<Article> page = new Page<>(current, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Article::getCreateTime);  // 只按时间排序，不限制发布状态
        Page<Article> result = articleMapper.selectPage(page, wrapper);
        result.getRecords().forEach(this::fillTags);
        return result;
    }

    /**
     * 为单篇文章填充标签名列表（私有辅助方法）
     *
     * 流程：
     *   查 article_tag 中间表 → 拿到 tag_id 列表
     *   → 查 tag 表 → 拿到 tag name 列表
     *   → 赋值给 article.tags
     */
    private void fillTags(Article article) {
        // 查中间表：该文章关联了哪些标签 ID
        List<ArticleTag> articleTags = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, article.getId()));
        if (!articleTags.isEmpty()) {
            List<Long> tagIds = articleTags.stream().map(ArticleTag::getTagId).toList();
            // 根据标签 ID 列表批量查询标签名
            List<String> tagNames = tagMapper.selectBatchIds(tagIds)
                    .stream().map(Tag::getName).collect(Collectors.toList());
            article.setTags(tagNames);
        }
    }

    /**
     * 清除文章相关缓存 — 在增/删/改文章后调用
     */
    private void clearArticleCache() {
        redisTemplate.delete("hot:articles");  // 热门文章缓存失效
        redisTemplate.delete("tag:list");      // 标签列表缓存失效
    }
}
