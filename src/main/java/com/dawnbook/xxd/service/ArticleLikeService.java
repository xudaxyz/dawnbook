package com.dawnbook.xxd.service;

/**
 * 文章点赞服务接口
 */
public interface ArticleLikeService {
    /**
     * 点赞文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否点赞成功
     */
    boolean likeArticle(Long userId, Long articleId);

    /**
     * 取消点赞文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否取消点赞成功
     */
    boolean unlikeArticle(Long userId, Long articleId);

    /**
     * 检查用户是否已点赞文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否已点赞
     */
    boolean isLiked(Long userId, Long articleId);

    /**
     * 获取文章的点赞数量
     * @param articleId 文章ID
     * @return 点赞数量
     */
    long getLikeCount(Long articleId);
}
