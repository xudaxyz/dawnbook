package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.ArticleShareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 文章转发控制器
 * 统一管理文章转发相关操作
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/share")
public class ArticleShareController {

    private final ArticleShareService articleShareService;

    /**
     * 转发文章
     *
     * @param articleId    文章ID
     * @param shareChannel 转发渠道
     * @param currentUser  当前登录用户
     * @return 转发结果
     */
    @RequireAuth
    @PostMapping("/article/{articleId}")
    public Result<?> shareArticle(@PathVariable Long articleId, @RequestParam(required = false) String shareChannel, @CurrentUser User currentUser) {
        log.info("用户转发文章: userId: {}, articleId: {}, channel: {}", currentUser.getId(), articleId, shareChannel);
        boolean success = articleShareService.shareArticle(currentUser.getId(), articleId, shareChannel);
        if (success) {
            return Result.success(ResponseCode.SHARE_SUCCESS);
        } else {
            return Result.success(ResponseCode.SHARED_ALREADY);
        }
    }

    /**
     * 取消转发文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 取消转发结果
     */
    @RequireAuth
    @PostMapping("/article/cancel/{articleId}")
    public Result<?> unshareArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("用户取消转发文章: userId: {}, articleId: {}", currentUser.getId(), articleId);
        boolean success = articleShareService.unshareArticle(currentUser.getId(), articleId);
        if (success) {
            return Result.success(ResponseCode.SHARED_CANCEL_SUCCESS);
        } else {
            return Result.success(ResponseCode.SHARED_NOT_YET);
        }
    }

    /**
     * 检查用户是否已转发文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 转发状态
     */
    @RequireAuth
    @GetMapping("/article/{articleId}/status")
    public Result<Boolean> checkShareStatus(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("检查用户转发状态: userId: {}, articleId: {}", currentUser.getId(), articleId);
        boolean isShared = articleShareService.isShared(currentUser.getId(), articleId);
        return Result.success(isShared);
    }

    /**
     * 获取文章的转发数量
     *
     * @param articleId 文章ID
     * @return 转发数量
     */
    @GetMapping("/article/{articleId}/count")
    public Result<Long> getShareCount(@PathVariable Long articleId) {
        log.info("获取文章转发数量: articleId: {}", articleId);
        long shareCount = articleShareService.getShareCount(articleId);
        return Result.success(shareCount);
    }
}
