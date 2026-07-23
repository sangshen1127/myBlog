package com.blog.module.comment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论实体 — 支持嵌套回复（评论的评论）
 *
 * ========== 评论的嵌套结构 ==========
 * 评论用 parentId 字段实现无限层级回复：
 *   顶级评论：parentId = NULL
 *   回复评论：parentId = 被回复的评论ID
 *
 * 数据库中所有评论平铺存储在一张表里，Service 层负责组装成树形结构。
 *
 * 例如：
 *   [评论1: id=1, parentId=null]  ← 顶级
 *     [回复: id=2, parentId=1]     ← 回复评论1
 *     [回复: id=3, parentId=1]     ← 回复评论1
 *   [评论2: id=4, parentId=null]  ← 顶级
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属文章 ID */
    private Long articleId;

    /** 父评论 ID：NULL=顶级评论，非NULL=回复某条评论 */
    private Long parentId;

    /** 评论者昵称 */
    private String nickname;

    /** 评论者邮箱（不会在前端展示，仅用于回复通知） */
    private String email;

    /** 评论内容 */
    private String content;

    /** 审核状态：0=待审核（游客提交后默认），1=已通过（管理员审核后） */
    private Integer isApproved;

    private LocalDateTime createTime;

    /**
     * 子回复列表 — 这是数据库中不存在的字段，由 Service 层动态组装
     * @TableField(exist = false) 告诉 MyBatis-Plus：不要往数据库里找这个字段
     */
    @TableField(exist = false)
    private List<Comment> children;
}
