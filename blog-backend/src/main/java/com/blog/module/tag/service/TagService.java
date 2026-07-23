package com.blog.module.tag.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.module.tag.entity.ArticleTag;
import com.blog.module.tag.entity.Tag;
import com.blog.module.tag.mapper.ArticleTagMapper;
import com.blog.module.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 标签Service
 */
@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取所有标签
     */
    public List<Tag> listTags() {
        return tagMapper.selectList(null);
    }

    /**
     * 创建标签
     */
    public Tag createTag(Tag tag) {
        // 检查重名
        Tag exist = tagMapper.selectOne(
                new LambdaQueryWrapper<Tag>().eq(Tag::getName, tag.getName()));
        if (exist != null) {
            throw new BusinessException("标签名已存在");
        }
        tagMapper.insert(tag);
        clearCache();
        return tag;
    }

    /**
     * 编辑标签
     */
    public Tag updateTag(Long id, Tag tag) {
        Tag exist = tagMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("标签不存在");
        }
        tag.setId(id);
        tagMapper.updateById(tag);
        clearCache();
        return tagMapper.selectById(id);
    }

    /**
     * 删除标签
     */
    @Transactional
    public void deleteTag(Long id) {
        // 先删除关联关系
        articleTagMapper.delete(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getTagId, id));
        tagMapper.deleteById(id);
        clearCache();
    }

    private void clearCache() {
        redisTemplate.delete("tag:list");
    }
}
