package com.blog.module.comment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.module.comment.entity.Comment;
import com.blog.module.comment.mapper.CommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论 Service
 *
 * ========== 核心亮点：评论树形结构 ==========
 * 数据库存的评论是扁平的（所有评论在同一张表），
 * getArticleComments() 方法在内存中把它们组装成树形结构（顶级评论 + 子回复）
 *
 * ========== 审核机制 ==========
 * 游客提交的评论默认 isApproved=0（待审核），管理员在后台审核通过后才会在前台显示。
 * 这是为了防止垃圾评论和不当言论。
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;

    /**
     * 获取某篇文章的评论 — 组装成树形嵌套结构
     *
     * 算法：
     *   1. 查出该文章所有已审核评论
     *   2. 把有 parentId 的评论按 parentId 分组（形成 Map<父ID, 子回复列表>）
     *   3. 遍历所有评论，parentId==null 的是顶级评论，从 Map 中捞出它的子回复
     */
    public List<Comment> getArticleComments(Long articleId) {
        // 查该文章所有已审核评论，按时间倒序
        List<Comment> allComments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getArticleId, articleId)
                        .eq(Comment::getIsApproved, 1)  // 只返回已审核通过的
                        .orderByDesc(Comment::getCreateTime));

        // Step 1: 把子回复按 parentId 分组
        // 结果示例：{ 1→[回复a, 回复b], 2→[回复c] }
        List<Comment> parents = new ArrayList<>();
        Map<Long, List<Comment>> childrenMap = allComments.stream()
                .filter(c -> c.getParentId() != null)  // 只要子回复
                .collect(Collectors.groupingBy(Comment::getParentId));

        // Step 2: 遍历，parentId==null 的是顶级评论，给它挂上子回复
        for (Comment comment : allComments) {
            if (comment.getParentId() == null) {
                comment.setChildren(childrenMap.getOrDefault(comment.getId(), new ArrayList<>()));
                parents.add(comment);
            }
        }

        return parents;
    }

    /**
     * 游客提交评论 — 做基本校验后入库，默认待审核
     */
    public Comment submitComment(Comment comment) {
        if (comment.getNickname() == null || comment.getNickname().isBlank()) {
            throw new BusinessException("昵称不能为空");
        }
        if (comment.getContent() == null || comment.getContent().isBlank()) {
            throw new BusinessException("评论内容不能为空");
        }
        comment.setIsApproved(0);  // 默认待审核
        commentMapper.insert(comment);
        return comment;
    }

    // ==================== 管理接口 ====================

    /** 后台评论列表：能看到所有评论（含待审核的） */
    public List<Comment> adminListComments() {
        return commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .orderByDesc(Comment::getCreateTime));
    }

    /** 审核通过 */
    public void approveComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setIsApproved(1);  // 标记为已通过
        commentMapper.updateById(comment);
    }

    /** 删除评论（同时删掉该评论下的所有子回复） */
    public void deleteComment(Long id) {
        // DELETE FROM comment WHERE parent_id = ? （删子回复）
        commentMapper.delete(
                new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, id));
        commentMapper.deleteById(id);  // 删自己
    }
}
