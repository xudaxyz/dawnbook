package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.ArticleTagDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.exception.ForbiddenException;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.vo.ArticleDetailVO;
import com.dawnbook.xxd.vo.ArticleStatResultVO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章Controller(前台)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/article")
public class ArticleController {

    private final ArticleService articleService;

    /**
     * 获取文章列表（支持分页、多条件查询）
     *
     * @param queryDTO 查询参数
     * @return 文章列表
     */
    @GetMapping
    public Result<PageResult<ArticleUserVO>> getArticleList(ArticleQueryDTO queryDTO) {
        log.info("获取文章列表, 查询参数:{}", queryDTO);
        PageResult<ArticleUserVO> result = articleService.getArticleList(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取文章详情
     *
     * @param articleId 文章ID
     * @return 文章详情
     */
    @GetMapping("/{articleId}")
    public Result<ArticleDetailVO> getArticleDetail(@PathVariable Long articleId) {
        log.info("获取文章详情, 文章ID:{}", articleId);
        ArticleDetailVO articleDetail = articleService.getArticleDetail(articleId);
        if (articleDetail == null) {
            log.warn("未找到文章详情, 文章ID:{}", articleId);
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }
        return Result.success(articleDetail);
    }

    /**
     * 获取最新文章列表
     *
     * @param limit 数量
     * @return 最新文章列表
     */
    @GetMapping("/latest")
    public Result<List<Article>> getLatestArticles(@RequestParam int limit) {
        log.info("获取最新文章列表");
        List<Article> articles = articleService.getLatestArticles(limit);
        return Result.success(articles);
    }

    /**
     * 获取热门文章列表
     *
     * @param limit 数量
     * @return 热门文章列表
     */
    @GetMapping("/hot")
    public Result<List<ArticleUserVO>> getHotArticles(@RequestParam int limit) {
        log.info("获取热门文章列表");
        List<ArticleUserVO> articleUserVOS = articleService.getHotArticles(limit);
        return Result.success(articleUserVOS);
    }

    /**
     * 获取用户文章列表
     *
     * @param userId   用户ID
     * @param queryDTO 查询参数
     * @return 文章列表
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<Article>> getUserArticles(@PathVariable Long userId, ArticleQueryDTO queryDTO) {
        log.info("根据用户ID获取文章列表, 用户ID:{}, 查询参数:{}", userId, queryDTO);
        queryDTO.setUserId(userId);
        PageResult<Article> result = articleService.getUserArticles(userId, queryDTO);
        return Result.success(result);
    }

    /**
     * 获取用户文章统计数据
     *
     * @param userId 用户ID
     * @param days   统计天数
     * @return 统计数据
     */
    @GetMapping("/stats/{userId}")
    public Result<ArticleStatResultVO> getUserArticleStats(@PathVariable Long userId, @RequestParam Integer days) {
        log.info("获取用户文章统计数据, 用户ID:{}, 统计天数:{}", userId, days);
        ArticleStatResultVO stats = articleService.getUserArticleStats(userId, days);
        return Result.success(stats);
    }

    /**
     * 创建文章
     *
     * @param articleTagDTO 文章数据
     * @param currentUser   当前登录用户
     * @return 创建结果
     */
    @RequireAuth
    @PostMapping
    public Result<Long> createArticle(@RequestBody ArticleTagDTO articleTagDTO, @CurrentUser User currentUser) {
        log.info("用户: {} 创建文章, 文章详情:{}", currentUser.getNickname(), articleTagDTO);
        articleTagDTO.setUserId(currentUser.getId());
        Long articleId = articleService.createArticle(articleTagDTO);
        return Result.success(articleId);
    }

    /**
     * 更新文章
     *
     * @param articleId     文章ID
     * @param articleTagDTO 文章和标签数据
     * @param currentUser   当前登录用户
     * @return 更新结果
     */
    @RequireAuth
    @PutMapping("/{articleId}")
    public Result<Boolean> updateArticle(@PathVariable Long articleId, @RequestBody ArticleTagDTO articleTagDTO, @CurrentUser User currentUser) {
        log.info("更新文章, 文章ID:{}, 用户ID:{}", articleId, currentUser.getId());
        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限:只有文章作者或管理员可以更新文章
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限更新该文章");
        }

        articleTagDTO.setId(articleId);
        // 确保作者信息不能被修改
        articleTagDTO.setUserId(existingArticle.getUserId());
        boolean success = articleService.updateArticle(articleTagDTO);
        return Result.success(success);
    }

    /**
     * 删除文章（逻辑删除）
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @RequireAuth
    @DeleteMapping("/{articleId}")
    public Result<?> deleteArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("删除文章, 文章ID:{}, 用户ID:{}", articleId, currentUser.getId());
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限:只有文章作者或管理员可以删除文章
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限删除该文章");
        }

        boolean result = articleService.deleteArticle(articleId);
        if (result) {
            return Result.success(ResponseCode.ARTICLE_DELETE_SUCCESS);
        } else {
            return Result.error(ResponseCode.ARTICLE_DELETE_FAILED);
        }
    }

    /**
     * 彻底删除文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @RequireAuth
    @DeleteMapping("/{articleId}/permanent")
    public Result<Boolean> permanentlyDeleteArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("彻底删除文章, 文章ID:{}, 用户ID:{}", articleId, currentUser.getId());
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限:只有文章作者或管理员可以彻底删除文章
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限彻底删除该文章");
        }

        boolean result = articleService.permanentlyDeleteArticle(articleId);
        return Result.success(result);
    }

    /**
     * 恢复文章
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 恢复结果
     */
    @RequireAuth
    @PostMapping("/{articleId}/restore")
    public Result<Boolean> restoreArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
        log.info("恢复文章, 文章ID:{}, 用户ID:{}", articleId, currentUser.getId());
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限:只有文章作者或管理员可以恢复文章
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限恢复该文章");
        }

        boolean result = articleService.restoreArticle(articleId);
        return Result.success(result);
    }

    /**
     * 设置文章置顶
     *
     * @param articleId   文章ID
     * @param top         是否置顶
     * @param currentUser 当前登录用户
     * @return 设置结果
     */
    @RequireAuth
    @PostMapping("/{articleId}/top")
    public Result<Boolean> setArticleTop(@PathVariable Long articleId, @RequestParam Boolean top, @CurrentUser User currentUser) {
        log.info("设置文章置顶, 文章ID:{}, 是否置顶:{}, 用户ID:{}", articleId, top, currentUser.getId());
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限:只有文章作者或管理员可以设置置顶
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限设置该文章置顶");
        }

        boolean result = articleService.setArticleTop(articleId, top);
        return Result.success(result);
    }

    /**
     * 增加文章浏览量
     *
     * @param articleId 文章ID
     * @return 操作结果
     */
    @PostMapping("/{articleId}/view")
    public Result<Void> increaseViewCount(@PathVariable Long articleId) {
        log.info("增加文章浏览量, 文章ID:{}", articleId);
        articleService.increaseViewCount(articleId);
        return Result.success();
    }
}
