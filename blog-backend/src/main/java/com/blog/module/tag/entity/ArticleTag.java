package com.blog.module.tag.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 文章-标签关联实体 — 对应数据库中间表 article_tag
 *
 * ========== 什么是"中间表"？ ==========
 * 文章(Article) 和 标签(Tag) 是"多对多"关系：
 *   一篇文章可以有多个标签（如 "Java"、"Spring"）
 *   一个标签下面可以有多篇文章
 *
 * 数据库里不能直接存"多对多"，需要一张中间表来桥接。
 * article_tag 表只有两列：article_id 和 tag_id，每行代表"这篇文章打了这个标签"。
 *
 * 例如：
 *   article_id=1, tag_id=2  → 文章1 有标签"Spring"
 *   article_id=1, tag_id=5  → 文章1 也有标签"教程"
 *   article_id=3, tag_id=2  → 文章3 也有标签"Spring"
 */
@Data
@TableName("article_tag")
public class ArticleTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文章 ID */
    private Long articleId;

    /** 标签 ID */
    private Long tagId;
}
