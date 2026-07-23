package com.blog.module.anime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.module.anime.entity.AnimeRecommend;
import com.blog.module.anime.mapper.AnimeRecommendMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 番剧推荐 Service
 */
@Service
@RequiredArgsConstructor
public class AnimeService {

    private final AnimeRecommendMapper animeMapper;

    /** 列出所有番剧，按评分从高到低排序 */
    public List<AnimeRecommend> listAnime() {
        return animeMapper.selectList(
                new LambdaQueryWrapper<AnimeRecommend>().orderByDesc(AnimeRecommend::getRating));
    }

    public AnimeRecommend createAnime(AnimeRecommend anime) {
        animeMapper.insert(anime);
        return anime;
    }

    public AnimeRecommend updateAnime(Long id, AnimeRecommend anime) {
        if (animeMapper.selectById(id) == null) {
            throw new BusinessException("番剧推荐不存在");
        }
        anime.setId(id);
        animeMapper.updateById(anime);
        return animeMapper.selectById(id);
    }

    public void deleteAnime(Long id) {
        animeMapper.deleteById(id);
    }
}
