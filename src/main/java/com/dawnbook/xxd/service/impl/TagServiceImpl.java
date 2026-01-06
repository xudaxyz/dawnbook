package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.exception.BusinessException;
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

    private static final String TAG_CACHE = "allTags";

    @Override
    public Tag getTagById(Long id, int deleted) {
        return tagMapper.selectById(id, deleted);
    }

    @Override
    public Tag getTagByName(String name) {
        Tag tag = tagMapper.selectByName(name, DawnConstant.NOT_DELETED);
        if (tag == null) {
            return null;
        }
        if (DawnConstant.DISABLED.equals(tag.getStatus())) {
            throw new BusinessException(ResponseCode.TAG_DISABLED, tag.getName());
        }
        return tag;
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
        tag.setSort(1);
        tag.setDeleted(DawnConstant.NOT_DELETED);
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());

        // 检查标签是否已存在
        Tag existingTag = tagMapper.selectByName(tag.getName(), DawnConstant.ALL);
        // 处理已存在标签
        if (existingTag != null) {
            if (DawnConstant.DISABLED.equals(existingTag.getStatus())) {
                // 标签已存在且被禁用, 不允许创建
                throw new BusinessException(ResponseCode.TAG_DISABLED, tag.getName());
            }
            if (DawnConstant.NOT_DELETED.equals(existingTag.getDeleted())) {
                // 标签已存在
                throw new BusinessException(ResponseCode.TAG_EXISTED, tag.getName());
            }
            // 如果标签被软删除, 则尝试恢复标签
            existingTag.setDeleted(DawnConstant.NOT_DELETED);
            existingTag.setUpdateTime(LocalDateTime.now());
            existingTag.setUseCount(existingTag.getUseCount() == null ? 0 : existingTag.getUseCount() + 1);
            existingTag.setCreateUserId(tag.getCreateUserId());

            boolean result = tagMapper.update(existingTag) > 0;
            if (result) {
                // 创建标签后清除缓存, 确保数据一致性
                redisUtils.delete(TAG_CACHE);
            }
            return result;
        }

        boolean result = tagMapper.insert(tag) > 0;
        if (result) {
            // 创建标签后清除缓存, 确保数据一致性
            redisUtils.delete(TAG_CACHE);
        }
        return result;
    }

    @Override
    public boolean updateTag(Tag tag) {
        tag.setUpdateTime(LocalDateTime.now());

        boolean result = tagMapper.update(tag) > 0;
        if (result) {
            // 更新标签后清除缓存, 确保数据一致性
            redisUtils.delete(TAG_CACHE);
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
            redisUtils.delete(TAG_CACHE);
        }
        return result;
    }

    @Override
    public List<Tag> getTagsByIds(List<Long> ids) {
        return tagMapper.selectByIds(ids, DawnConstant.NOT_DELETED);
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
    public List<Tag> getTagsByAdmin(int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        return tagMapper.selectByAdmin(offset, pageSize);
    }

    @Override
    public long getTagCount(int deleted) {
        return tagMapper.countAll(deleted);
    }

    @Override
    public boolean updateTagStatus(Long id, int status) {
        if (DawnConstant.ENABLED != status && DawnConstant.DISABLED != status) {
            throw new BusinessException(ResponseCode.STATUS_INVALID);
        }
        Tag tag = tagMapper.selectById(id, DawnConstant.NOT_DELETED);

        if (tag == null) {
            throw new BusinessException(ResponseCode.TAG_NOT_FOUND);
        }
        int deleted = status == DawnConstant.ENABLED ? DawnConstant.NOT_DELETED : DawnConstant.DELETED;
        int result = tagMapper.updateTagStatus(id, status, deleted);
        if (result > 0) {
            // 更新标签状态后清除缓存, 确保数据一致性
            redisUtils.delete(TAG_CACHE);
        }
        return result > 0;
    }

    @Override
    public boolean restoreTag(Long id) {
        Tag tag = tagMapper.selectById(id, DawnConstant.DELETED);
        if (tag == null) {
            return true;
        }

        int result = tagMapper.restoreById(id);
        if (result > 0) {
            // 更新标签状态后清除缓存, 确保数据一致性
            redisUtils.delete(TAG_CACHE);
        }
        return result > 0;
    }

    @Override
    public boolean permanentDeleteTag(Long id) {
        Tag tag = tagMapper.selectById(id, DawnConstant.ALL);
        if (tag == null) {
            return true;
        }
        int result = tagMapper.permanentDeleteById(id);
        if (result > 0) {
            // 更新标签状态后清除缓存, 确保数据一致性
            redisUtils.delete(TAG_CACHE);
        }
        return result > 0;
    }
}