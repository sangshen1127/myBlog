package com.blog.module.tag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.tag.entity.ArticleTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章-标签关联 Mapper — 操作中间表 article_tag
 */
@Mapper
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {
}
