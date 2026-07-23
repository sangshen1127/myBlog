package com.blog.module.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图库图片实体 — 对应数据库 image_gallery 表
 *
 * 每行记录一张上传的图片（插画、壁纸、照片等），可按分类浏览
 */
@Data
@TableName("image_gallery")
public class ImageGallery {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 图片访问路径，如 "/uploads/abc123.png" */
    private String imageUrl;

    /** 图片分类，如 "插画"、"壁纸"、"截图" */
    private String category;

    /** 图片描述/标题 */
    private String description;

    private LocalDateTime createTime;
}
