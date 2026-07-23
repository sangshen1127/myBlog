package com.blog.module.tag.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签实体 — 对应数据库 tag 表
 *
 * 标签用于给文章分类。区别于"分类"（一个文章只能属于一个分类），
 * 标签更灵活：一篇文章可以打多个标签。
 */
@Data
@TableName("tag")
public class Tag {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标签名，如 "Java"、"前端"、"二次元" */
    private String name;

    /** 标签颜色（十六进制，用于前端渲染彩色标签徽章），如 "#FF6B9D" */
    private String color;

    private LocalDateTime createTime;
}
