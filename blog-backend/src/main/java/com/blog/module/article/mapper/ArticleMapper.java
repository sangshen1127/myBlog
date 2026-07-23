package com.blog.module.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.article.entity.Article;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章 Mapper — 操作数据库的"钥匙"
 *
 * ========== 为什么这个接口是空的，却能操作数据库？ ==========
 * 核心秘密在 extends BaseMapper<Article>：
 * BaseMapper 是 MyBatis-Plus 提供的接口，它内置了所有常用的增删改查方法：
 *   selectById(id)        → SELECT ... FROM article WHERE id=?
 *   selectList(wrapper)   → SELECT ... FROM article WHERE ...
 *   selectPage(page, w)   → SELECT ... FROM article WHERE ... LIMIT ...
 *   insert(entity)        → INSERT INTO article VALUES(...)
 *   updateById(entity)    → UPDATE article SET ... WHERE id=?
 *   deleteById(id)        → DELETE FROM article WHERE id=?
 *
 * 你一个方法都不用写，MyBatis-Plus 自动帮你生成所有 CRUD！
 * 如果有特殊查询需求（比如复杂多表联查），才需要在这个接口里手动写方法。
 *
 * @Mapper 注解告诉 MyBatis：「这是一个 Mapper 接口，请管理它」
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
