package com.blog.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论 Mapper — 继承 BaseMapper 后自动拥有全套 CRUD 方法，无需手写 SQL
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
