package com.blog.module.tag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.tag.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 标签 Mapper — 继承 BaseMapper 自动拥有 CRUD，无需手写 SQL
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}
