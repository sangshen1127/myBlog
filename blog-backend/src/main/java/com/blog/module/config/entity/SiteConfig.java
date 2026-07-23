package com.blog.module.config.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 站点配置实体 — 整张表只有一行数据（id=1），存博客的全局设置
 *
 * ========== "单行表"设计模式 ==========
 * site_config 表永远只存一行记录（id=1）。
 * 每次更新直接用 updateById(1L)，不用 insert。
 * 这种设计适合"全局配置"场景：博客标题、主题色、关于页面等。
 */
@Data
@TableName("site_config")
public class SiteConfig {

    /** 固定为 1，因为只有一行配置 */
    @TableId
    private Long id;

    /** 博客标题（显示在浏览器标签和导航栏） */
    private String blogTitle;

    /** 博客副标题/描述 */
    private String blogSubtitle;

    /** "关于我"页面内容（Markdown 格式） */
    private String aboutMe;

    /** 博主头像路径 */
    private String avatarUrl;

    /** 社交链接列表（JSON 字符串，前端解析），如 [{"name":"GitHub","url":"..."}] */
    private String socialLinks;

    /** 主题色（十六进制），用于 CSS 变量 */
    private String themeColor;

    /** 暗色模式：0=关闭，1=开启（用户可在前端手动切换覆盖这个默认值） */
    private Integer darkMode;
}
