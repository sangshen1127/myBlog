package com.blog.module.gallery.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.module.gallery.entity.ImageGallery;
import com.blog.module.gallery.mapper.ImageGalleryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 图库 Service — 处理图片上传到磁盘 + 记录到数据库
 *
 * ========== 文件上传流程 ==========
 * 1. 校验文件不为空
 * 2. 用 Hutool 的 IdUtil 生成 UUID 文件名（防止重名覆盖）
 * 3. 保存到磁盘的 uploads/ 目录
 * 4. 把图片路径等信息写入数据库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GalleryService {

    private final ImageGalleryMapper galleryMapper;

    /** 上传文件存储目录，从配置文件读取 */
    @Value("${upload.path:./uploads/}")
    private String uploadPath;

    /** 图库列表（分页，可选分类筛选） */
    public Page<ImageGallery> listGallery(Integer current, Integer size, String category) {
        Page<ImageGallery> page = new Page<>(current, size);
        LambdaQueryWrapper<ImageGallery> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isBlank()) {
            wrapper.eq(ImageGallery::getCategory, category);
        }
        wrapper.orderByDesc(ImageGallery::getCreateTime);
        return galleryMapper.selectPage(page, wrapper);
    }

    /**
     * 上传图片 — 存磁盘 + 记录数据库
     */
    public ImageGallery uploadImage(MultipartFile file, String category, String description) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择文件");
        }

        // 生成唯一文件名：UUID + 原扩展名，避免重名覆盖
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".png";
        String fileName = IdUtil.fastSimpleUUID() + ext;  // 如 "a1b2c3d4.png"

        // 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                log.error("无法创建上传目录: {}", dir.getAbsolutePath());
                throw new BusinessException("上传目录创建失败");
            }
        }

        // 保存到磁盘
        try {
            File destFile = new File(dir, fileName);
            file.transferTo(destFile);  // MultipartFile.transferTo() 是 Spring 提供的便捷方法
            log.info("文件上传成功: {}", destFile.getAbsolutePath());
        } catch (IOException e) {
            log.error("文件上传失败, 目录: {}, 文件名: {}", dir.getAbsolutePath(), fileName, e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        // 记录到数据库（存相对路径，前端拼接域名后访问）
        String imageUrl = "/uploads/" + fileName;

        ImageGallery image = new ImageGallery();
        image.setImageUrl(imageUrl);
        image.setCategory(category);
        image.setDescription(description);
        galleryMapper.insert(image);
        return image;
    }

    /** 编辑图片信息 */
    public ImageGallery updateImage(Long id, ImageGallery image) {
        if (galleryMapper.selectById(id) == null) {
            throw new BusinessException("图片不存在");
        }
        image.setId(id);
        galleryMapper.updateById(image);
        return galleryMapper.selectById(id);
    }

    /** 删除图片（只删数据库记录，磁盘上的文件保留——防止误删） */
    public void deleteImage(Long id) {
        galleryMapper.deleteById(id);
    }
}
