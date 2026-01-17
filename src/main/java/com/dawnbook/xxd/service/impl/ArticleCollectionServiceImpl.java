package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.NotificationType;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.ArticleCollection;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.mapper.ArticleCollectionMapper;
import com.dawnbook.xxd.service.ArticleCollectionService;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.service.NotificationService;
import com.dawnbook.xxd.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章收藏服务实现类
 */
@Service
@RequiredArgsConstructor
public class ArticleCollectionServiceImpl implements ArticleCollectionService {

    private final ArticleCollectionMapper articleCollectionMapper;
    private final ArticleService articleService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean collectArticle(Long userId, Long articleId) {
        // 检查是否已经收藏
        if (isCollected(userId, articleId)) {
            return false;
        }

        // 添加收藏记录
        ArticleCollection articleCollection = new ArticleCollection();
        articleCollection.setUserId(userId);
        articleCollection.setArticleId(articleId);
        // 设置默认参数
        LocalDateTime now = LocalDateTime.now();
        articleCollection.setCreateTime(now);
        articleCollection.setUpdateTime(now);
        articleCollection.setCollectTime(now); // 设置收藏时间
        articleCollection.setDeleted(DawnConstant.NOT_DELETED);
        articleCollectionMapper.insert(articleCollection);

        // 更新文章收藏数
        articleService.updateCollectCount(articleId, 1);
        // 更新用户文章数
        userService.updateCollectCount(userId, 1);
        
        // 发送收藏通知(如果收藏者不是文章作者自己)
        Article article = articleService.getArticleById(articleId);
        if (article != null && !userId.equals(article.getUserId())) {
            // 获取收藏者用户名
            User collector = userService.getUserById(userId);
            String collectorName = collector != null ? collector.getNickname() : "用户";
            
            notificationService.sendNotification(
                    article.getUserId(), // 接收者ID(文章作者)
                    userId, // 发送者ID(收藏用户)
                    NotificationType.COLLECT, // 通知类型：收藏
                    articleId, // 相关对象ID(文章ID)
                    "文章收藏通知", // 通知标题
                    String.format("您的文章《%s》被%s收藏了!", article.getTitle(), collectorName) // 个性化通知内容
            );
        }
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unCollectArticle(Long userId, Long articleId) {
        // 检查是否已经收藏
        if (!isCollected(userId, articleId)) {
            return false;
        }

        // 删除收藏记录
        articleCollectionMapper.deleteByUserIdAndArticleId(userId, articleId);
        // 更新文章收藏数
        articleService.updateCollectCount(articleId, -1);
        // 更新用户文章数
        userService.updateCollectCount(userId, -1);
        return true;
    }

    @Override
    public boolean isCollected(Long userId, Long articleId) {
        int count = articleCollectionMapper.countByUserIdAndArticleId(userId, articleId);
        return count > 0;
    }

    @Override
    public long getCollectCount(Long articleId) {
        return articleCollectionMapper.countByArticleId(articleId);
    }

    @Override
    public long getUserCollectCount(Long userId) {
        return articleCollectionMapper.countByUserId(userId);
    }

    @Override
    public List<Article> getUserCollectedArticles(Long userId, int page, int pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        return articleCollectionMapper.selectArticlesByUserId(userId, offset, pageSize);
    }
}