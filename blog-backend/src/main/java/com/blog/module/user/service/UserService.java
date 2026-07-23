package com.blog.module.user.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.common.util.JwtUtil;
import com.blog.module.user.entity.User;
import com.blog.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 用户认证 Service — 登录验证和用户信息查询
 *
 * ========== 登录流程 ==========
 * 1. 校验用户名和密码不为空
 * 2. 从数据库查用户
 * 3. 用 BCrypt 比对密码（不能直接比较字符串！因为数据库存的是密文）
 * 4. 生成 JWT Token
 * 5. Token 存入 Redis（支持强制登出：管理员删掉 Redis 里的 Token，用户下次请求就失效了）
 *
 * ========== BCrypt 是什么？ ==========
 * BCrypt 是一种单向哈希加密算法，特点：
 *   - 同样的密码每次加密结果不同（因为随机加盐）
 *   - 不能从密文反推明文
 *   - 验证只能用 matches(明文, 密文) 比较
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;  // BCrypt 加密器
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 登录 — 校验用户名密码，返回 JWT Token
     */
    public String login(String username, String password) {
        // Step 1: 参数校验
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }

        // Step 2: 查用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户名或密码错误");  // 不告诉攻击者"用户不存在"
        }

        // Step 3: 比密码（用 BCrypt 的 matches 方法，不能直接 equals）
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // Step 4: 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // Step 5: Token 存入 Redis，有效期 7 天
        // key="token:1"，可以方便地通过删除这个 key 来强制用户重新登录
        redisTemplate.opsForValue().set(
                "token:" + user.getId(),
                token,
                7, TimeUnit.DAYS);

        return token;
    }

    /**
     * 获取当前登录用户信息（不返回密码字段）
     */
    public User getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 关键：把密码设为 null，绝对不能把密码密文返回给前端！
        user.setPassword(null);
        return user;
    }
}
