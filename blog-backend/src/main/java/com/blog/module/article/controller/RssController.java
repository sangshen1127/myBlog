package com.blog.module.article.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.module.article.entity.Article;
import com.blog.module.article.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * RSS 订阅接口 — 让读者通过 RSS 阅读器订阅你的博客
 *
 * ========== RSS 是什么？ ==========
 * RSS（Really Simple Syndication）是一种 XML 格式的内容订阅标准。
 * 读者用 Feedly、Inoreader 等 RSS 阅读器输入你的 RSS 地址，
 * 每次你发新文章，阅读器会自动抓取，不用读者每天来刷网页。
 *
 * 这个接口返回的不是 JSON，而是 XML（produces = APPLICATION_XML_VALUE）。
 * RSS 2.0 标准格式：<rss><channel><item>...</item></channel></rss>
 */
@RestController
@RequiredArgsConstructor
public class RssController {

    private final ArticleMapper articleMapper;  // 只读，直接调 Mapper 就够了，不需要 Service

    /**
     * 生成 RSS Feed — 返回最近 20 篇已发布文章的 RSS XML
     */
    @GetMapping(value = "/api/rss", produces = MediaType.APPLICATION_XML_VALUE)
    public String rss() {
        // 查最近 20 篇已发布文章
        List<Article> articles = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getIsPublished, 1)
                        .orderByDesc(Article::getCreateTime)
                        .last("LIMIT 20"));

        // 手写 XML（用 StringBuilder 拼接，简单直接）
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<rss version=\"2.0\">\n");
        xml.append("<channel>\n");
        xml.append("<title>Anime Blog</title>\n");
        xml.append("<link>http://localhost</link>\n");
        xml.append("<description>二次元个人博客</description>\n");

        // RSS 标准日期格式
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z");

        for (Article article : articles) {
            xml.append("<item>\n");
            xml.append("<title>").append(escapeXml(article.getTitle())).append("</title>\n");
            xml.append("<link>http://localhost/post/").append(article.getId()).append("</link>\n");
            xml.append("<description>").append(escapeXml(
                    article.getSummary() != null ? article.getSummary() : "")).append("</description>\n");
            xml.append("<pubDate>").append(article.getCreateTime().format(fmt)).append("</pubDate>\n");
            xml.append("<guid>http://localhost/post/").append(article.getId()).append("</guid>\n");
            xml.append("</item>\n");
        }

        xml.append("</channel>\n");
        xml.append("</rss>");
        return xml.toString();
    }

    /**
     * XML 转义 — 标题或摘要中如果有 & < > " 这些特殊字符，
     * 在 XML 中必须转义，否则 XML 格式会出错
     */
    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
