package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.ArticleShare;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.mapper.ArticleShareMapper;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.service.ArticleShareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章转发服务实现类
 * 实现文章转发相关的业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleShareServiceImpl implements ArticleShareService {

    private final ArticleShareMapper articleShareMapper;
    private final ArticleService articleService;

    /**
     * 转发文章
     *
     * @param userId      用户ID
     * @param articleId   文章ID
     * @param shareChannel 转发渠道
     * @return 转发结果
     */
    @Override
    @Transactional
    public boolean shareArticle(Long userId, Long articleId, String shareChannel) {
        // 检查文章是否存在
        if (articleService.getArticleById(articleId) == null) {
            log.warn("文章不存在: articleId = {}", articleId);
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查是否已转发
        ArticleShare existingShare = articleShareMapper.selectByUserIdAndArticleId(userId, articleId);
        if (existingShare != null) {
            log.info("用户已转发该文章: userId = {}, articleId = {}", userId, articleId);
            return false;
        }

        // 创建转发记录
        ArticleShare articleShare = new ArticleShare();
        articleShare.setUserId(userId);
        articleShare.setArticleId(articleId);
        articleShare.setShareTime(LocalDateTime.now());
        articleShare.setShareChannel(shareChannel);

        // 插入转发记录
        int result = articleShareMapper.insert(articleShare);
        if (result <= 0) {
            log.error("转发文章失败: userId = {}, articleId = {}", userId, articleId);
            return false;
        }

        // 更新文章转发数
        articleService.updateShareCount(articleId, 1);
        return true;
    }

    /**
     * 取消转发文章
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 取消转发结果
     */
    @Override
    @Transactional
    public boolean unshareArticle(Long userId, Long articleId) {
        // 检查是否已转发
        ArticleShare existingShare = articleShareMapper.selectByUserIdAndArticleId(userId, articleId);
        if (existingShare == null) {
            log.info("用户未转发该文章: userId = {}, articleId = {}", userId, articleId);
            return false;
        }

        // 软删除转发记录
        int result = articleShareMapper.deleteByUserIdAndArticleId(userId, articleId);
        if (result <= 0) {
            log.error("取消转发文章失败: userId = {}, articleId = {}", userId, articleId);
            return false;
        }

        // 更新文章转发数
        articleService.updateShareCount(articleId, -1);
        return true;
    }

    /**
     * 检查用户是否已转发文章
     *
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 是否已转发
     */
    @Override
    public boolean isShared(Long userId, Long articleId) {
        ArticleShare existingShare = articleShareMapper.selectByUserIdAndArticleId(userId, articleId);
        return existingShare != null;
    }

    /**
     * 获取文章的转发数量
     *
     * @param articleId 文章ID
     * @return 转发数量
     */
    @Override
    public long getShareCount(Long articleId) {
        return articleShareMapper.countByArticleId(articleId);
    }

    /**
     * 获取用户的转发数量
     *
     * @param userId 用户ID
     * @return 转发数量
     */
    @Override
    public long getUserShareCount(Long userId) {
        return articleShareMapper.countByUserId(userId);
    }

    /**
     * 根据文章ID获取转发记录
     *
     * @param articleId 文章ID
     * @return 转发记录列表
     */
    @Override
    public List<ArticleShare> getSharesByArticleId(Long articleId) {
        return articleShareMapper.selectByArticleId(articleId);
    }

    /**
     * 根据用户ID获取转发记录
     *
     * @param userId 用户ID
     * @return 转发记录列表
     */
    @Override
    public List<ArticleShare> getSharesByUserId(Long userId) {
        return articleShareMapper.selectByUserId(userId);
    }
}
