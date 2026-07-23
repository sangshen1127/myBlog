package com.blog.module.article.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章实体类 — 一个 Article 对象对应数据库 article 表中的一行数据
 *
 * ========== 关键注解解释 ==========
 * @Data           → Lombok：自动生成 getter/setter/toString/equals/hashCode
 * @TableName      → MyBatis-Plus：指定这个类映射到哪张数据库表
 * @TableId        → MyBatis-Plus：标记主键字段，IdType.AUTO = 数据库自增
 * @TableField(exist=false) → 告诉 MyBatis-Plus：这个字段在数据库表中不存在，不要映射
 *
 * ========== 实体类和数据库表的关系 ==========
 * Java 字段名（驼峰命名）         数据库列名（下划线命名）
 *   id        ←→  id（主键，自增）
 *   title     ←→  title
 *   summary   ←→  summary（文章摘要）
 *   content   ←→  content（Markdown 正文）
 *   coverImage ←→ cover_image（封面图片路径）
 *   viewCount ←→  view_count（浏览量）
 *   isPublished ←→ is_published（0=草稿，1=已发布）
 *   createTime ←→ create_time（创建时间）
 *   updateTime ←→ update_time（更新时间）
 *   tags      ←→ 数据库没有这个列！运行时动态填充（见 Service 的 fillTags 方法）
 */
@Data
@TableName("article")
public class Article {

    /** 文章ID，数据库自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文章标题 */
    private String title;

    /** 文章摘要（显示在列表卡片上） */
    private String summary;

    /** 文章正文（Markdown 格式） */
    private String content;

    /** 封面图片路径，如 "/uploads/xxx.png" */
    private String coverImage;

    /** 浏览量（每次打开文章详情 +1） */
    private Integer viewCount;

    /** 发布状态：0=草稿（只有管理后台能看到），1=已发布（所有人都能看到） */
    private Integer isPublished;

    /** 创建时间（LocalDateTime 是 Java 8 的日期时间类，比老旧的 Date 好用） */
    private LocalDateTime createTime;

    /** 最后更新时间 */
    private LocalDateTime updateTime;

    /**
     * 文章关联的标签名列表（如 ["Java", "Spring Boot"]）
     * @TableField(exist = false) 告诉 MyBatis-Plus：数据库表里没有这个列，别去找
     * 这个字段在 Service 层的 fillTags() 方法中被动态填充
     */
    @TableField(exist = false)
    private List<String> tags;
}
