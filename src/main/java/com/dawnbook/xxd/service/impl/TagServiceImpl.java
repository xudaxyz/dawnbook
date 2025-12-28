package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.mapper.ArticleTagMapper;
import com.dawnbook.xxd.mapper.TagMapper;
import com.dawnbook.xxd.service.TagService;
import com.dawnbook.xxd.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 标签Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;

    private final ArticleTagMapper articleTagMapper;

    private final RedisUtils redisUtils;

    @Override
    public Tag getTagById(Long id) {
        return tagMapper.selectById(id);
    }

    @Override
    public Tag getTagByName(String name) {
        return tagMapper.selectByName(name);
    }

    @Override
    public List<Tag> getAllTags() {
        // 先从缓存中查询所有标签
        String key = "allTags";
        List<Tag> tagList = redisUtils.get(key, new TypeReference<>() {
        });

        if (tagList != null && !tagList.isEmpty()) {
            return tagList;
        }
        tagList = tagMapper.selectAll();

        // 将查询到的数据放入缓存中
        if (tagList != null && !tagList.isEmpty()) {
            redisUtils.set(key, tagList, 7, TimeUnit.DAYS);
        }

        return tagList;
    }

    @Override
    public boolean createTag(Tag tag) {
        // 如果是用户自定义tag, 则tag使用次数为1. 如果是管理员在后台创建的tag, 则使用次数为0
        if (tag.getUseCount() == null) {
            tag.setUseCount(0L);
        }
        // 设置默认值
        tag.setStatus(DawnConstant.ENABLED);
        tag.setDeleted(DawnConstant.NOT_DELETED);
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());

        // 检查标签是否已存在
        Tag existingTag = tagMapper.selectByName(tag.getName());
        if (existingTag != null) {
            throw new RuntimeException("标签名称已存在");
        }

        boolean result = tagMapper.insert(tag) > 0;
        if (result) {
            // 创建标签后清除缓存, 确保数据一致性
            redisUtils.delete("allTags");
        }
        return result;
    }

    @Override
    public boolean updateTag(Tag tag) {
        tag.setUpdateTime(LocalDateTime.now());

        boolean result = tagMapper.update(tag) > 0;
        if (result) {
            // 更新标签后清除缓存, 确保数据一致性
            redisUtils.delete("allTags");
        }
        return result;
    }

    @Transactional
    @Override
    public boolean deleteTag(Long id) {
        // 先删除文章标签关联
        articleTagMapper.deleteByTagId(id);

        // 执行软删除标签
        Tag updateTag = new Tag();
        updateTag.setId(id);
        updateTag.setDeleted(0);
        updateTag.setUpdateTime(LocalDateTime.now());
        boolean result = tagMapper.update(updateTag) > 0;

        if (result) {
            // 删除标签后清除缓存, 确保数据一致性
            redisUtils.delete("allTags");
        }
        return result;
    }

    @Override
    public List<Tag> getTagsByIds(List<Long> ids) {
        // 由于TagMapper接口中没有直接的批量查询方法, 这里可以逐个查询
        // 实际项目中可以在TagMapper中添加批量查询方法来优化性能
        List<Tag> tags = new java.util.ArrayList<>();
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                Tag tag = tagMapper.selectById(id);
                if (tag != null) {
                    tags.add(tag);
                }
            }
        }
        return tags;
    }

    @Override
    public List<Tag> listArticleTagsByArticleId(Long articleId) {
        return List.of();
    }

    @Override
    public List<Tag> getTagsByPage(int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        return tagMapper.selectByPage(offset, pageSize);
    }

    @Override
    public long getTagCount() {
        return tagMapper.countAll();
    }
}