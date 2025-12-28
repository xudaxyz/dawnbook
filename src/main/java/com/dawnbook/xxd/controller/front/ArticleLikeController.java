package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.ArticleLikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 文章点赞控制器
 * 统一管理文章点赞相关功能
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/articles/{articleId}/likes")
public class ArticleLikeController {

    private final ArticleLikeService articleLikeService;

    /**
     * 点赞文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 点赞结果
     */
    @RequireAuth
    @PostMapping
    public Result<?> likeArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        boolean success = articleLikeService.likeArticle(currentUser.getId(), articleId);
        if (success) {
            return Result.success(ResponseCode.LIKE_SUCCESS);
        } else {
            return Result.success(ResponseCode.LIKE_ALREADY_EXIST);
        }
    }

    /**
     * 取消点赞文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 取消点赞结果
     */
    @RequireAuth
    @DeleteMapping
    public Result<?> unlikeArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        boolean success = articleLikeService.unlikeArticle(currentUser.getId(), articleId);
        if (success) {
            return Result.success(ResponseCode.UNLIKE_SUCCESS);
        } else {
            return Result.success(ResponseCode.LIKE_NOT_YET);
        }
    }

    /**
     * 检查用户是否已点赞文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 是否已点赞
     */
    @RequireAuth
    @GetMapping("/status")
    public Result<Boolean> checkLikeStatus(@PathVariable Long articleId, @CurrentUser User currentUser) {
        boolean isLiked = articleLikeService.isLiked(currentUser.getId(), articleId);
        return Result.success(isLiked);
    }

    /**
     * 获取文章的点赞数量
     *
     * @param articleId 文章ID
     * @return 点赞数量
     */
    @GetMapping("/count")
    public Result<Long> getLikeCount(@PathVariable Long articleId) {
        long likeCount = articleLikeService.getLikeCount(articleId);
        return Result.success(likeCount);
    }

    /**
     * 检查是否已点赞（兼容旧接口）
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 是否已点赞
     */
    @RequireAuth
    @GetMapping("/is-liked")
    public Result<Boolean> isArticleLiked(@PathVariable Long articleId, @CurrentUser User currentUser) {
        boolean isLiked = articleLikeService.isLiked(currentUser.getId(), articleId);
        return Result.success(isLiked);
    }
}