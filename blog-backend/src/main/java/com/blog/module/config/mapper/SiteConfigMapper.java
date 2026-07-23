package com.blog.module.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.config.entity.SiteConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站点配置 Mapper — 操作 site_config 表（只有一行数据的单行配置表）
 */
@Mapper
public interface SiteConfigMapper extends BaseMapper<SiteConfig> {
}
