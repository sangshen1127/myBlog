package com.blog.module.comment.controller;

import com.blog.common.dto.Result;
import com.blog.module.comment.entity.Comment;
import com.blog.module.comment.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论 Controller — 公共接口和管理接口分上下两半
 */
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // ==================== 公共接口 ====================

    /**
     * 获取某篇文章的评论列表（已组装成树形结构）
     * 示例：GET /api/articles/3/comments
     */
    @GetMapping("/api/articles/{articleId}/comments")
    public Result<List<Comment>> listByArticle(@PathVariable Long articleId) {
        return Result.ok(commentService.getArticleComments(articleId));
    }

    /**
     * 游客提交评论（提交后需管理员审核才能公开显示）
     */
    @PostMapping("/api/comments")
    public Result<Comment> submit(@RequestBody Comment comment) {
        return Result.ok(commentService.submitComment(comment));
    }

    // ==================== 管理接口（需登录）====================

    /**
     * 后台评论列表（含待审核的）
     */
    @GetMapping("/api/admin/comments")
    public Result<List<Comment>> adminList() {
        return Result.ok(commentService.adminListComments());
    }

    /**
     * 审核通过一条评论（isApproved: 0→1）
     */
    @PutMapping("/api/admin/comments/{id}/approve")
    public Result<?> approve(@PathVariable Long id) {
        commentService.approveComment(id);
        return Result.ok();
    }

    /**
     * 删除评论（会同时删除该评论的所有子回复）
     */
    @DeleteMapping("/api/admin/comments/{id}")
    public Result<?> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.ok();
    }
}
