package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Tag;

import java.util.List;

/**
 * 文章标签接口
 */
public interface ArticleTagService {

    /**
     * 根据文章ID获取标签列表
     * @param articleId 文章ID
     * @return 标签列表
     */
    List<Tag> listArticleTagsByArticleId(Long articleId);
    
    /**
     * 更新文章标签
     * @param articleId 文章Id
     * @param userId 用户ID
     * @param tagList 标签列表
     * @return 更新结果
     */
    boolean updateArticleTags(Long articleId, Long userId, List<Tag> tagList);
    
    /**
     * 创建文章标签关联
     * @param articleId 文章Id
     * @param userId 用户ID
     * @param tagList 标签列表
     * @return 创建结果
     */
    boolean createArticleTags(Long articleId, Long userId, List<Tag> tagList);
}
