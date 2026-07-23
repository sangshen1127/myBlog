package com.blog.module.tag.controller;

import com.blog.common.dto.Result;
import com.blog.module.tag.entity.Tag;
import com.blog.module.tag.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签 Controller — 标签的 CRUD
 *
 * 注意：/api/tags 是公开接口（访客能看到所有标签），
 * /api/admin/tags 是管理接口（需要登录才能增删改）
 */
@RestController
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    // ==================== 公共接口 ====================

    /** 获取所有标签（用于首页标签云、文章筛选） */
    @GetMapping("/api/tags")
    public Result<List<Tag>> list() {
        return Result.ok(tagService.listTags());
    }

    // ==================== 管理接口 ====================

    /** 创建新标签 */
    @PostMapping("/api/admin/tags")
    public Result<Tag> create(@RequestBody Tag tag) {
        return Result.ok(tagService.createTag(tag));
    }

    /** 编辑标签（修改名称或颜色） */
    @PutMapping("/api/admin/tags/{id}")
    public Result<Tag> update(@PathVariable Long id, @RequestBody Tag tag) {
        return Result.ok(tagService.updateTag(id, tag));
    }

    /** 删除标签（会先删除该标签与所有文章的关联关系） */
    @DeleteMapping("/api/admin/tags/{id}")
    public Result<?> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.ok();
    }
}
