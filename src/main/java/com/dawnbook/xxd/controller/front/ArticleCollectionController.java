package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.ArticleCollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章收藏控制器
 * 统一管理收藏相关的所有功能
 */
@Slf4j
@RestController()
@RequiredArgsConstructor
@RequestMapping("/collection")
public class ArticleCollectionController {

    private final ArticleCollectionService articleCollectionService;

    /**
     * 收藏文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 收藏结果
     */
    @RequireAuth
    @PostMapping("/collect/{articleId}")
    public Result<?> collectArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("用户收藏文章: userId: {}, articleId: {}", currentUser.getId(), articleId);
        boolean success = articleCollectionService.collectArticle(currentUser.getId(), articleId);
        if (success) {
            return Result.success(ResponseCode.COLLECTION_SUCCESS);
        } else {
            return Result.success(ResponseCode.COLLECTION_ALREADY_EXIST);
        }
    }

    /**
     * 取消收藏文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 取消收藏结果
     */
    @RequireAuth
    @PostMapping("unCollect/{articleId}")
    public Result<?> unCollectArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("用户取消收藏文章, userId: {}, articleId: {}", currentUser.getId(), articleId);
        boolean success = articleCollectionService.unCollectArticle(currentUser.getId(), articleId);
        if (success) {
            return Result.success(ResponseCode.CANCEL_COLLECTION_SUCCESS);
        } else {
            return Result.success(ResponseCode.COLLECTION_NOT_YET);
        }
    }

    /**
     * 检查用户是否已收藏文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 是否已收藏
     */
    @RequireAuth
    @GetMapping("/collectStatus/{articleId}")
    public Result<Boolean> checkCollectStatus(@PathVariable Long articleId, @CurrentUser User currentUser) {
        boolean isCollected = articleCollectionService.isCollected(currentUser.getId(), articleId);
        return Result.success(isCollected);
    }

    /**
     * 获取文章的收藏数量
     *
     * @param articleId 文章ID
     * @return 收藏数量
     */
    @GetMapping("/articleCount/{articleId}")
    public Result<Long> getCollectCount(@PathVariable Long articleId) {
        long collectCount = articleCollectionService.getCollectCount(articleId);
        return Result.success(collectCount);
    }

    /**
     * 获取当前用户的收藏数量
     *
     * @param currentUser 当前登录用户
     * @return 收藏数量
     */
    @RequireAuth
    @GetMapping("/userCollect/Count/")
    public Result<Long> getUserCollectCount(@CurrentUser User currentUser) {
        long collectCount = articleCollectionService.getUserCollectCount(currentUser.getId());
        return Result.success(collectCount);
    }

    /**
     * 获取用户收藏的文章列表
     *
     * @param page        当前页码
     * @param pageSize    每页大小
     * @param currentUser 当前登录用户
     * @return 收藏的文章列表
     */
    @RequireAuth
    @GetMapping("/userCollections")
    public Result<PageResult<Article>> getUserCollectedArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @CurrentUser User currentUser) {
        List<Article> articles = articleCollectionService.getUserCollectedArticles(currentUser.getId(), page, pageSize);
        long total = articleCollectionService.getUserCollectCount(currentUser.getId());
        return Result.success(PageResult.build(articles, total, page, pageSize));
    }
}