package com.blog.module.friend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 友情链接实体 — 展示博主的友站
 */
@Data
@TableName("friend_link")
public class FriendLink {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 对方站点名称 */
    private String siteName;

    /** 对方站点 URL */
    private String url;

    /** 对方站点的一句话描述 */
    private String description;

    /** 对方站点头像/Logo 图片 */
    private String avatar;

    /** 排序序号（数字越小越靠前） */
    private Integer sortOrder;

    private LocalDateTime createTime;
}
