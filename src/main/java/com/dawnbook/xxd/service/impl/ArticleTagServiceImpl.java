package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.ArticleTag;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleTagMapper;
import com.dawnbook.xxd.service.ArticleTagService;
import com.dawnbook.xxd.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 文章标签Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleTagServiceImpl implements ArticleTagService {

    private final ArticleTagMapper articleTagMapper;
    private final TagService tagService;

    @Override
    public List<Tag> listArticleTagsByArticleId(Long articleId) {
        if (articleId == null) {
            return null;
        }
        return articleTagMapper.selectByArticleId(articleId);
    }
    
    @Override
    @Transactional
    public boolean updateArticleTags(Long articleId, Long userId, List<Tag> tagList) {
        if (tagList == null || tagList.isEmpty()) {
            // 如果标签列表为空, 删除所有关联
            articleTagMapper.deleteByArticleId(articleId);
            return true;
        }
        
        // 先删除旧的关联
        int deleted = articleTagMapper.deleteByArticleId(articleId);
        if (deleted < 0) {
            throw new BusinessException(ResponseCode.TAG_DELETE_FAILED);
        }
        
        // 创建新的关联
        return processArticleTags(articleId, userId, tagList);
    }
    
    @Override
    @Transactional
    public boolean createArticleTags(Long articleId, Long userId, List<Tag> tagList) {
        if (tagList == null || tagList.isEmpty()) {
            return true;
        }
        
        return processArticleTags(articleId, userId, tagList);
    }
    
    /**
     * 处理文章标签的核心逻辑
     * @param userId 用户ID
     * @param tagList 标签列表
     * @return 处理结果
     */
    private boolean processArticleTags(Long articleId, Long userId, List<Tag> tagList) {
        // 处理标签: 区分已有标签和新标签
        Set<Long> allTagIds = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();
        
        // 分离已有标签和新标签
        List<Tag> newTags = new ArrayList<>();
        List<Long> existedTagIds = new ArrayList<>();
        
        for (Tag tag : tagList) {
            if (tag.getId() != null) {
                // 已有标签, 直接添加ID
                existedTagIds.add(tag.getId());
            } else {
                // 新标签, 需要创建
                newTags.add(tag);
            }
        }
        
        // 处理已有标签
        if (!existedTagIds.isEmpty()) {
            allTagIds.addAll(existedTagIds);
        }
        
        // 处理新标签
        if (!newTags.isEmpty()) {
            for (Tag newTag : newTags) {
                // 检查标签名称是否已存在
                Tag existingTag = tagService.getTagByName(newTag.getName());
                if (existingTag != null) {
                    // 标签名称已存在, 使用已有标签ID
                    allTagIds.add(existingTag.getId());
                } else {
                    // 标签不存在, 创建新标签
                    newTag.setStatus(DawnConstant.ENABLED);
                    newTag.setCreateUserId(userId);
                    newTag.setDescription(newTag.getName());
                    newTag.setColor("#0000FF"); // 默认颜色: 蓝色
                    newTag.setUseCount(1L);
                    newTag.setSort(0);

                    // 创建新标签
                    boolean tagCreated = tagService.createTag(newTag);
                    if (tagCreated) {
                        allTagIds.add(newTag.getId());
                    }
                }
            }
        }
        
        // 建立文章标签关联
        if (!allTagIds.isEmpty()) {
            List<ArticleTag> articleTags = new ArrayList<>();
            for (Long tagId : allTagIds) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setTagId(tagId);
                articleTag.setArticleId(articleId);
                articleTag.setDeleted(DawnConstant.NOT_DELETED);
                articleTag.setCreateTime(now);
                articleTag.setUpdateTime(now);
                articleTags.add(articleTag);
            }
            int inserted = articleTagMapper.batchInsert(articleTags);
            if (inserted < 0) {
                throw new BusinessException(ResponseCode.TAG_RELATED_FAILED);
            }
        }
        
        return true;
    }
}
