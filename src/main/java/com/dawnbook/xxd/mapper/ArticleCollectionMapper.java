package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.ArticleCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章收藏Mapper
 */
@Mapper
public interface ArticleCollectionMapper {

    /**
     * 添加文章收藏
     *
     * @param articleCollection 文章收藏实体
     * @return 影响行数
     */
    int insert(ArticleCollection articleCollection);

    /**
     * 删除文章收藏
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     */
    void deleteByUserIdAndArticleId(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 检查用户是否已收藏文章
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 收藏记录数量
     */
    int countByUserIdAndArticleId(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 获取用户收藏的文章数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    long countByUserId(@Param("userId") Long userId);

    /**
     * 获取文章的收藏数量
     *
     * @param articleId 文章ID
     * @return 收藏数量
     */
    long countByArticleId(@Param("articleId") Long articleId);

    /**
     * 获取用户收藏的文章列表
     *
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit  每页数量
     * @return 文章列表
     */
    List<Article> selectArticlesByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
}