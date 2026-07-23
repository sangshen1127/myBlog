package com.blog.module.friend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.module.friend.entity.FriendLink;
import com.blog.module.friend.mapper.FriendLinkMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class FriendLinkService {

    private final FriendLinkMapper friendLinkMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public List<FriendLink> listFriends() {
        return friendLinkMapper.selectList(
                new LambdaQueryWrapper<FriendLink>().orderByAsc(FriendLink::getSortOrder));
    }

    public FriendLink createFriend(FriendLink friendLink) {
        friendLinkMapper.insert(friendLink);
        clearCache();
        return friendLink;
    }

    public FriendLink updateFriend(Long id, FriendLink friendLink) {
        if (friendLinkMapper.selectById(id) == null) {
            throw new BusinessException("友链不存在");
        }
        friendLink.setId(id);
        friendLinkMapper.updateById(friendLink);
        clearCache();
        return friendLinkMapper.selectById(id);
    }

    public void deleteFriend(Long id) {
        friendLinkMapper.deleteById(id);
        clearCache();
    }

    private void clearCache() {
        redisTemplate.delete("friend:list");
    }
}
