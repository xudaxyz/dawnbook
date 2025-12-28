package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.ArticleTag;
import com.dawnbook.xxd.entity.model.Tag;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文章标签关联Mapper接口
 */
@Mapper
public interface ArticleTagMapper {
    /**
     * 根据文章ID查询关联标签
     * @param articleId 文章ID
     * @return 文章标签关联列表
     */
    List<Tag> selectByArticleId(@NotNull Long articleId);
    
    /**
     * 根据标签ID查询关联文章
     * @param tagId 标签ID
     * @return 文章标签关联列表
     */
    List<ArticleTag> selectByTagId(Long tagId);
    
    /**
     * 批量插入文章标签关联
     * @param articleTags 文章标签关联列表
     * @return 影响行数
     */
    int batchInsert(List<ArticleTag> articleTags);


    /**
     * 根据文章ID删除关联标签
     * @param articleId 文章ID
     * @return 影响行数
     */
    int deleteByArticleId(Long articleId);
    
    /**
     * 根据标签ID删除关联
     * @param tagId 标签ID
     * @return 影响行数
     */
    int deleteByTagId(Long tagId);
}