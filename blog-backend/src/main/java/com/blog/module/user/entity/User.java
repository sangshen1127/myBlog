package com.blog.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体 — 博主登录账号
 *
 * 注意：password 存的是 BCrypt 加密后的密文，不是明文！
 * 即使数据库泄露，别人也无法直接拿到密码。
 * 验证密码用 PasswordEncoder.matches(明文, 密文) 比较。
 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名 */
    private String username;

    /** 登录密码（BCrypt 加密后的密文，不是明文！） */
    private String password;

    /** 显示昵称 */
    private String nickname;

    /** 头像图片路径 */
    private String avatar;

    private LocalDateTime createTime;
}
