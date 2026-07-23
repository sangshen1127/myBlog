package com.blog.module.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.message.entity.Message;
import org.apache.ibatis.annotations.Mapper;

/**
 * 留言 Mapper — 继承 BaseMapper 自动拥有 CRUD
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
