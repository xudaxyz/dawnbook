package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.ArticleLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章点赞Mapper接口
 */
@Mapper
public interface ArticleLikeMapper {
    /**
     * 插入文章点赞记录
     *
     * @param articleLike 文章点赞记录
     * @return 插入结果
     */
    int insert(ArticleLike articleLike);

    /**
     * 根据用户ID和文章ID删除文章点赞记录
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     */
    void deleteByUserIdAndArticleId(Long userId, Long articleId);

    /**
     * 根据用户ID和文章ID查询文章点赞记录
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 文章点赞记录
     */
    ArticleLike selectByUserIdAndArticleId(Long userId, Long articleId);

    /**
     * 根据文章ID统计点赞数
     *
     * @param articleId 文章ID
     * @return 点赞数
     */
    long countByArticleId(Long articleId);
}
