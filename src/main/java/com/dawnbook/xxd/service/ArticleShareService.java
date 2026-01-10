package com.dawnbook.xxd.service;

import com.dawnbook.xxd.entity.model.ArticleShare;

import java.util.List;

/**
 * 文章转发服务接口
 * 提供文章转发相关的业务逻辑
 */
public interface ArticleShareService {

    /**
     * 转发文章
     *
     * @param userId      用户ID
     * @param articleId   文章ID
     * @param shareChannel 转发渠道
     * @return 转发结果
     */
    boolean shareArticle(Long userId, Long articleId, String shareChannel);

    /**
     * 取消转发文章
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 取消转发结果
     */
    boolean unshareArticle(Long userId, Long articleId);

    /**
     * 检查用户是否已转发文章
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 是否已转发
     */
    boolean isShared(Long userId, Long articleId);

    /**
     * 获取文章的转发数量
     *
     * @param articleId 文章ID
     * @return 转发数量
     */
    long getShareCount(Long articleId);

    /**
     * 获取用户的转发数量
     *
     * @param userId 用户ID
     * @return 转发数量
     */
    long getUserShareCount(Long userId);

    /**
     * 根据文章ID获取转发记录
     *
     * @param articleId 文章ID
     * @return 转发记录列表
     */
    List<ArticleShare> getSharesByArticleId(Long articleId);

    /**
     * 根据用户ID获取转发记录
     *
     * @param userId 用户ID
     * @return 转发记录列表
     */
    List<ArticleShare> getSharesByUserId(Long userId);
}
