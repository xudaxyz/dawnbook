package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.ArticleShare;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文章转发Mapper
 * 提供文章转发相关的数据库操作
 */
@Mapper
public interface ArticleShareMapper {

    /**
     * 插入文章转发记录
     *
     * @param articleShare 文章转发对象
     * @return 插入结果
     */
    int insert(ArticleShare articleShare);

    /**
     * 根据用户ID和文章ID查询转发记录
     *
     * @param userId   用户ID
     * @param articleId 文章ID
     * @return 转发记录
     */
    ArticleShare selectByUserIdAndArticleId(Long userId, Long articleId);

    /**
     * 根据用户ID和文章ID删除转发记录(软删除)
     *
     * @param userId   用户ID
     * @param articleId 文章ID
     * @return 删除结果
     */
    int deleteByUserIdAndArticleId(Long userId, Long articleId);

    /**
     * 根据文章ID查询转发记录
     *
     * @param articleId 文章ID
     * @return 转发记录列表
     */
    List<ArticleShare> selectByArticleId(Long articleId);

    /**
     * 根据用户ID查询转发记录
     *
     * @param userId 用户ID
     * @return 转发记录列表
     */
    List<ArticleShare> selectByUserId(Long userId);

    /**
     * 根据文章ID统计转发数量(只统计未删除的记录)
     *
     * @param articleId 文章ID
     * @return 转发数量
     */
    long countByArticleId(Long articleId);

    /**
     * 根据用户ID统计转发数量(只统计未删除的记录)
     *
     * @param userId 用户ID
     * @return 转发数量
     */
    long countByUserId(Long userId);
}
