package com.blog.module.anime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 番剧推荐实体 — 记录博主看过/想看的番剧
 *
 * ========== BigDecimal 是什么？ ==========
 * BigDecimal 是 Java 中用来精确表示小数的类。
 * float/double 会有精度问题（比如 0.1 + 0.2 != 0.3），
 * 金融计算和评分系统必须用 BigDecimal。
 * 数据库中对应 DECIMAL 类型。
 */
@Data
@TableName("anime_recommend")
public class AnimeRecommend {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 番剧名称 */
    private String title;

    /** 封面图片路径 */
    private String coverImage;

    /** 评分（精确小数，如 8.5） */
    private BigDecimal rating;

    /** 博主短评 */
    private String comment;

    /** 观看状态：WANT_TO_WATCH（想看）/ WATCHING（在看）/ WATCHED（已看完） */
    private String status;

    private LocalDateTime createTime;
}
