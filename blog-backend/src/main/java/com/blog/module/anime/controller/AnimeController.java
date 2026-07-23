package com.blog.module.anime.controller;

import com.blog.common.dto.Result;
import com.blog.module.anime.entity.AnimeRecommend;
import com.blog.module.anime.service.AnimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 番剧推荐 Controller — 前台展示番剧列表（按评分排序），后台管理增删改
 */
@RestController
@RequiredArgsConstructor
public class AnimeController {

    private final AnimeService animeService;

    /** 前台番剧列表（按评分从高到低排序） */
    @GetMapping("/api/anime")
    public Result<List<AnimeRecommend>> list() {
        return Result.ok(animeService.listAnime());
    }

    /** 添加番剧推荐 */
    @PostMapping("/api/admin/anime")
    public Result<AnimeRecommend> create(@RequestBody AnimeRecommend anime) {
        return Result.ok(animeService.createAnime(anime));
    }

    /** 编辑番剧信息 */
    @PutMapping("/api/admin/anime/{id}")
    public Result<AnimeRecommend> update(@PathVariable Long id, @RequestBody AnimeRecommend anime) {
        return Result.ok(animeService.updateAnime(id, anime));
    }

    /** 删除番剧推荐 */
    @DeleteMapping("/api/admin/anime/{id}")
    public Result<?> delete(@PathVariable Long id) {
        animeService.deleteAnime(id);
        return Result.ok();
    }
}
