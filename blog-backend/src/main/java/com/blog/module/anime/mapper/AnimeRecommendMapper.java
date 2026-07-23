package com.blog.module.anime.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.module.anime.entity.AnimeRecommend;
import org.apache.ibatis.annotations.Mapper;

/**
 * 番剧推荐 Mapper
 */
@Mapper
public interface AnimeRecommendMapper extends BaseMapper<AnimeRecommend> {
}
