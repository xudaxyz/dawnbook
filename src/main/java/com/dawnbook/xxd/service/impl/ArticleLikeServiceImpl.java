package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.ArticleLike;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleLikeMapper;
import com.dawnbook.xxd.mapper.ArticleMapper;
import com.dawnbook.xxd.service.ArticleLikeService;
import com.dawnbook.xxd.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 文章点赞服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleLikeServiceImpl implements ArticleLikeService {

    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleService articleService;
    private final ArticleMapper articleMapper;

    @Override
    @Transactional
    public boolean likeArticle(Long userId, Long articleId) {
        // 检查文章是否存在
        Article article = articleService.getArticleById(articleId);
        if (article == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查是否已点赞
        ArticleLike existingLike = articleLikeMapper.selectByUserIdAndArticleId(userId, articleId);
        if (existingLike != null) {
            // 已点赞，无需重复点赞
            return false;
        }

        // 插入点赞记录
        ArticleLike articleLike = new ArticleLike();
        articleLike.setUserId(userId);
        articleLike.setArticleId(articleId);
        articleLike.setCreateTime(LocalDateTime.now());
        articleLike.setUpdateTime(LocalDateTime.now());
        articleLike.setDeleted(DawnConstant.NOT_DELETED); // 1表示未删除
        articleLikeMapper.insert(articleLike);

        // 增加文章点赞数
        articleMapper.updateLikeCount(articleId, 1);
        return true;
    }

    @Override
    @Transactional
    public boolean unlikeArticle(Long userId, Long articleId) {
        // 检查文章是否存在
        Article article = articleService.getArticleById(articleId);
        if (article == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查是否已点赞
        ArticleLike existingLike = articleLikeMapper.selectByUserIdAndArticleId(userId, articleId);
        if (existingLike == null) {
            // 未点赞，无需取消点赞
            return false;
        }

        // 删除点赞记录
        articleLikeMapper.deleteByUserIdAndArticleId(userId, articleId);

        // 减少文章点赞数
        articleService.updateLikeCount(articleId, -1);
        return true;
    }

    @Override
    public boolean isLiked(Long userId, Long articleId) {
        ArticleLike articleLike = articleLikeMapper.selectByUserIdAndArticleId(userId, articleId);
        return articleLike != null;
    }

    @Override
    public long getLikeCount(Long articleId) {
        return articleLikeMapper.countByArticleId(articleId);
    }
}
