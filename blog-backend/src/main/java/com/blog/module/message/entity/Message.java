package com.blog.module.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言实体 — 对应留言板（弹幕墙）功能
 *
 * 和评论(Comment)的区别：
 * 留言是给整个博客的（不绑定文章），评论是针对某一篇文章的
 * 留言限制 200 字，像弹幕一样展示在页面上
 */
@Data
@TableName("message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 留言者昵称 */
    private String nickname;

    /** 留言内容（最多 200 字） */
    private String content;

    /** 审核状态：0=待审核，1=已通过 */
    private Integer isApproved;

    private LocalDateTime createTime;
}
