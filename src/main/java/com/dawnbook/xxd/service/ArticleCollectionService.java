package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.Article;

import java.util.List;

/**
 * 文章收藏服务接口
 */
public interface ArticleCollectionService {

    /**
     * 收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否收藏成功
     */
    boolean collectArticle(Long userId, Long articleId);

    /**
     * 取消收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否取消收藏成功
     */
    boolean unCollectArticle(Long userId, Long articleId);

    /**
     * 检查用户是否已收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否已收藏
     */
    boolean isCollected(Long userId, Long articleId);

    /**
     * 获取文章的收藏数量
     * @param articleId 文章ID
     * @return 收藏数量
     */
    long getCollectCount(Long articleId);

    /**
     * 获取用户收藏的文章数量
     * @param userId 用户ID
     * @return 收藏数量
     */
    long getUserCollectCount(Long userId);
    
    /**
     * 获取用户收藏的文章列表
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 文章列表
     */
    List<Article> getUserCollectedArticles(Long userId, int page, int pageSize);
}