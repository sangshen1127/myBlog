package com.blog.module.gallery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.dto.Result;
import com.blog.module.gallery.entity.ImageGallery;
import com.blog.module.gallery.service.GalleryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图库 Controller — 图片的展示和上传
 *
 * 上传图片用 @RequestParam 接收 MultipartFile（文件二进制数据），
 * 不能用 @RequestBody 接收 JSON
 */
@RestController
@RequiredArgsConstructor
public class GalleryController {

    private final GalleryService galleryService;

    /**
     * 图库列表（支持按分类筛选）
     */
    @GetMapping("/api/gallery")
    public Result<Page<ImageGallery>> list(
            @RequestParam(value = "page", defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", defaultValue = "20") Integer size,
            @RequestParam(required = false) String category) {
        return Result.ok(galleryService.listGallery(current, size, category));
    }

    /**
     * 上传图片到图库
     * enctype=multipart/form-data，用 @RequestParam 接收文件
     */
    @PostMapping("/api/admin/gallery")
    public Result<ImageGallery> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String description) {
        return Result.ok(galleryService.uploadImage(file, category, description));
    }

    /** 编辑图片信息（分类、描述） */
    @PutMapping("/api/admin/gallery/{id}")
    public Result<ImageGallery> update(@PathVariable Long id, @RequestBody ImageGallery image) {
        return Result.ok(galleryService.updateImage(id, image));
    }

    /** 删除图片 */
    @DeleteMapping("/api/admin/gallery/{id}")
    public Result<?> delete(@PathVariable Long id) {
        galleryService.deleteImage(id);
        return Result.ok();
    }

    /**
     * 通用文件上传 — 用于上传文章封面等（不录入图库，只是存文件返回路径）
     * 返回的是图片的访问 URL，前端拿到后填入文章的 coverImage 字段
     */
    @PostMapping("/api/admin/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        ImageGallery image = galleryService.uploadImage(file, "其他", null);
        return Result.ok(image.getImageUrl());
    }
}
