package com.blog.module.article.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.dto.Result;
import com.blog.module.article.entity.Article;
import com.blog.module.article.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章 Controller — 处理前端发来的 HTTP 请求
 *
 * ========== Controller 的职责（记住三个字：转发员）==========
 * Controller 不做业务逻辑，它只做三件事：
 *   1. 接收请求（URL 路径、查询参数、请求体）
 *   2. 调用对应的 Service 方法
 *   3. 把 Service 返回的结果包在 Result 里返回给前端
 *
 * ========== 常用注解速查 ==========
 * @RestController  = @Controller + @ResponseBody（返回 JSON，不是 HTML）
 * @GetMapping      = 处理 GET 请求（查数据）
 * @PostMapping     = 处理 POST 请求（新增数据）
 * @PutMapping      = 处理 PUT 请求（修改数据）
 * @DeleteMapping   = 处理 DELETE 请求（删除数据）
 * @PathVariable    = 从 URL 路径中取值，如 /api/articles/{id} → id
 * @RequestParam    = 从 URL 查询参数中取值，如 ?page=1&pageSize=10
 * @RequestBody     = 从请求体（POST/PUT 的 JSON 数据）中取值
 *
 * ========== 区分前台接口和后台接口 ==========
 * /api/articles/*   → 前台（所有人能访问）
 * /api/admin/*      → 后台（需要登录，SecurityConfig 里配置了鉴权）
 */
@RestController
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // ==================== 前台（公开）接口 ====================

    /**
     * 文章列表（分页）
     * 请求示例：GET /api/articles?page=1&pageSize=10&tag=Java&keyword=Spring
     * @param current 页码，默认 1
     * @param size    每页条数，默认 10
     * @param tag     按标签筛选，可选
     * @param keyword 按关键词搜索，可选
     */
    @GetMapping("/api/articles")
    public Result<Page<Article>> list(
            @RequestParam(value = "page", defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer size,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword) {
        return Result.ok(articleService.listArticles(current, size, tag, keyword));
    }

    /**
     * 热门文章（侧边栏展示）
     * 请求示例：GET /api/articles/hot
     */
    @GetMapping("/api/articles/hot")
    public Result<List<Article>> hot() {
        return Result.ok(articleService.getHotArticles());
    }

    /**
     * 文章详情
     * 请求示例：GET /api/articles/3
     * 注意：每次访问浏览量 +1
     */
    @GetMapping("/api/articles/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        return Result.ok(articleService.getArticleDetail(id));
    }

    /**
     * 上一篇文章（用于文章底部导航）
     */
    @GetMapping("/api/articles/{id}/prev")
    public Result<Article> prev(@PathVariable Long id) {
        return Result.ok(articleService.getPrevArticle(id));
    }

    /**
     * 下一篇文章（用于文章底部导航）
     */
    @GetMapping("/api/articles/{id}/next")
    public Result<Article> next(@PathVariable Long id) {
        return Result.ok(articleService.getNextArticle(id));
    }

    // ==================== 后台（管理）接口 ====================

    /**
     * 管理后台文章列表（含草稿，不过滤 isPublished）
     */
    @GetMapping("/api/admin/articles")
    public Result<Page<Article>> adminList(
            @RequestParam(value = "page", defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer size) {
        return Result.ok(articleService.adminListArticles(current, size));
    }

    /**
     * 新建文章
     * 请求体 JSON：{ "title": "...", "content": "...", "tagIds": [1, 3, 5] }
     * 使用 Map<String, Object> 接收是为了兼容前端传给 tagIds 时可能是整数列表
     */
    @PostMapping("/api/admin/articles")
    public Result<Article> create(@RequestBody Map<String, Object> body) {
        Article article = parseArticle(body);
        @SuppressWarnings("unchecked")
        List<Integer> tagIdsInt = (List<Integer>) body.get("tagIds");
        // JavaScript 的数字默认是整数，JSON 解析过来是 Integer，需要转成 Long
        List<Long> tagIds = tagIdsInt != null
                ? tagIdsInt.stream().map(Long::valueOf).toList() : null;
        return Result.ok(articleService.createArticle(article, tagIds));
    }

    /**
     * 编辑文章
     */
    @PutMapping("/api/admin/articles/{id}")
    public Result<Article> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Article article = parseArticle(body);
        @SuppressWarnings("unchecked")
        List<Integer> tagIdsInt = (List<Integer>) body.get("tagIds");
        List<Long> tagIds = tagIdsInt != null
                ? tagIdsInt.stream().map(Long::valueOf).toList() : null;
        return Result.ok(articleService.updateArticle(id, article, tagIds));
    }

    /**
     * 删除文章（会同时删除标签关联）
     */
    @DeleteMapping("/api/admin/articles/{id}")
    public Result<?> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.ok();  // 删除操作不需要返回数据
    }

    /**
     * 私有方法：把前端传来的 JSON Map 转成 Article 对象
     * 因为 Map 的 value 类型是 Object，需要手动做类型转换
     */
    private Article parseArticle(Map<String, Object> body) {
        Article article = new Article();
        article.setTitle((String) body.get("title"));
        article.setSummary((String) body.get("summary"));
        article.setContent((String) body.get("content"));
        article.setCoverImage((String) body.get("coverImage"));
        if (body.get("isPublished") != null) {
            article.setIsPublished((Integer) body.get("isPublished"));
        }
        return article;
    }
}
