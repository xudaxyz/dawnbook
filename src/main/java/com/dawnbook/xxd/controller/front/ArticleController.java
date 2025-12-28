package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.converter.ArticleTagDTOConverter;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.ArticleTagDTO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.exception.ForbiddenException;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.vo.ArticleDetailVO;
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
    private final ArticleTagDTOConverter articleTagDTOConverter;


    /**
     * 根据类型获取文章列表(支持最新、热门、推荐)
     *
     * @param articleType 文章类型 (支持最新、热门、推荐)
     * @param pageSize    每页大小
     * @param pageNum     页码
     * @return 文章列表
     */
    @GetMapping("/{articleType}")
    public Result<PageResult<ArticleUserVO>> getArticleListByType(@PathVariable String articleType,
                                                                   @RequestParam int pageNum,
                                                                   @RequestParam int pageSize
    ) {
        log.info("获取文章列表, 查询参数:{}", articleType);
        List<ArticleUserVO> articles = articleService.getArticlesByType(articleType, pageSize, pageNum);
        int total = 0;
        if (articles != null && !articles.isEmpty()) {
            total = articles.size();
        }

        PageResult<ArticleUserVO> pageResponse = PageResult.build(
                articles,
                (long) total,
                pageNum,
                pageSize
        );
        return Result.success(pageResponse);
    }

    /**
     * 获取文章详情
     *
     * @param articleId 文章ID
     * @return 文章详情
     */
    @GetMapping("/detail/{articleId}")
    public Result<ArticleDetailVO> getArticleDetailById(@PathVariable Long articleId) {
        log.info("获取文章详情, 文章ID:{}", articleId);
        // 增加浏览量
        articleService.increaseViewCount(articleId);
        // 获取文章详情信息
        ArticleDetailVO articleDetail = articleService.getArticleDetail(articleId);
        if (articleDetail == null) {
            log.warn("未找到文章详情, 文章ID:{}", articleId);
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }
        return Result.success(articleDetail);
    }





    /**
     * 根据用户ID获取用户文章列表
     *
     * @param userId   用户ID
     * @param queryDTO 查询参数 {pageNum, pageSize, status}
     * @return 文章列表
     */
    @GetMapping("/{userId}/userArticles")
    public Result<PageResult<Article>> getUserArticles(@PathVariable Long userId, ArticleQueryDTO queryDTO) {
        log.info("根据用户ID获取文章列表, 用户ID:{}, 查询参数:{}", userId, queryDTO);
        // 设置用户ID到查询参数中
        queryDTO.setUserId(userId);
        List<Article> articles = articleService.getArticlesByQuery(queryDTO);
        int total = articleService.getTotalArticlesByQuery(queryDTO);
        PageResult<Article> pageResponse = PageResult.build(
                articles,
                (long) total,
                queryDTO.getPageNum(),
                queryDTO.getPageSize()
        );
        return Result.success(pageResponse);
    }

    /**
     * 获取用户文章统计数据
     *
     * @param currentUser 当前登录用户
     * @param queryDTO    统计参数 {days}
     * @return 统计数据
     */
    @RequireAuth
    @GetMapping("/stats")
    public Result<?> getUserArticleStats(@CurrentUser User currentUser, ArticleQueryDTO queryDTO) {
        log.info("获取用户文章统计数据, 用户ID:{}, 查询参数:{}", currentUser.getId(), queryDTO);
        // TODO 方法待实现
        return Result.success();
    }

    /**
     * 创建文章
     *
     * @param articleTagDTO 文章和标签信息
     * @param currentUser   当前登录用户
     * @return 创建结果
     */
    @RequireAuth
    @PostMapping("/create")
    public Result<?> createArticle(@RequestBody ArticleTagDTO articleTagDTO,
                                   @CurrentUser User currentUser) {
        log.info("创建文章, 文章信息:{}, 用户ID:{}", articleTagDTO, currentUser.getId());
        Article article = articleTagDTOConverter.toArticle(articleTagDTO);
        List<Tag> tagList = articleTagDTO.getTagList();

        // 设置文章作者
        article.setUserId(currentUser.getId());

        if (tagList != null && tagList.size() > 10) {
            return Result.error(ResponseCode.TAG_MORE_THAN_TEN);
        }

        boolean result = articleService.createArticle(article, tagList);
        if (result) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_CREATE_FAILED);
        }
    }

    /**
     * 更新文章
     *
     * @param articleId     文章ID
     * @param articleTagDTO 文章和标签信息
     * @param currentUser   当前登录用户
     * @return 更新结果
     */
    @RequireAuth
    @PostMapping("/update/{articleId}")
    public Result<Article> updateArticle(@PathVariable Long articleId,
                                         @RequestBody ArticleTagDTO articleTagDTO,
                                         @CurrentUser User currentUser) {
        log.info("更新文章, 文章ID:{}, 文章信息:{}, 用户ID:{}", articleId, articleTagDTO, currentUser.getId());
        Article article = articleTagDTOConverter.toArticle(articleTagDTO);
        List<Tag> tagList = articleTagDTO.getTagList();

        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        if (tagList != null && !tagList.isEmpty() && tagList.size() > 10) {
            return Result.error(ResponseCode.TAG_MORE_THAN_TEN);
        }

        // 检查权限:只有文章作者或管理员可以更新文章
        if (!currentUser.getId().equals(existingArticle.getUserId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限更新该文章");
        }
        article.setId(articleId);
        // 确保作者信息不能被修改
        article.setUserId(existingArticle.getUserId());
        boolean success = articleService.updateArticle(article, tagList);
        if (success) {
            return Result.success(article);
        } else {
            throw new BusinessException(ResponseCode.ARTICLE_UPDATE_FAILED);
        }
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
    public Result<?> setArticleTop(@PathVariable Long articleId,
                                   @RequestParam Boolean top,
                                   @CurrentUser User currentUser) {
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
        if (result) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_TOP_SET_FAILED);
        }
    }

    /**
     * 恢复文章(从回收站恢复)
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 恢复结果
     */
    @RequireAuth
    @PostMapping("/{articleId}/restore")
    public Result<?> restoreArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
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
        if (result) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_RESTORE_FAILED);
        }
    }

    /**
     * 分享文章
     *
     * @param articleId 文章ID
     * @return 分享结果
     */
    @PostMapping("/{articleId}/share")
    public Result<?> shareArticle(@PathVariable Long articleId) {
        log.info("分享文章, 文章ID:{}", articleId);
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }
        articleService.updateShareCount(articleId, 1);
        return Result.success();
    }

    /**
     * 删除文章(逻辑删除，移至回收站)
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
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_DELETE_FAILED);
        }
    }

    /**
     * 彻底删除文章(物理删除)
     *
     * @param articleId   文章ID
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @RequireAuth
    @DeleteMapping("/{articleId}/permanently")
    public Result<?> permanentlyDeleteArticle(@PathVariable Long articleId, @CurrentUser User currentUser) {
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
        if (result) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_DELETE_FAILED);
        }
    }

    /**
     * 根据分类ID获取文章列表
     *
     * @param categoryId 分类ID
     * @param pageSize    每页大小
     * @param pageNum     页码
     * @return 文章列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<PageResult<ArticleUserVO>> getArticlesByCategory(@PathVariable Long categoryId,
                                                                   @RequestParam int pageSize,
                                                                   @RequestParam int pageNum) {
        log.info("根据分类ID获取文章列表, 分类ID:{}", categoryId);
        List<ArticleUserVO> articleUserVOList = articleService.getArticleUsersByCategory(categoryId, pageSize, pageNum);
        log.info("根据分类ID: {} 查询到的文章列表: {}", categoryId, articleUserVOList);
        int total = 0;
        if(articleUserVOList != null && !articleUserVOList.isEmpty()){
            total = articleUserVOList.size();
        }
        PageResult<ArticleUserVO> pageResponse = PageResult.build(
                articleUserVOList,
                (long) total,
                pageSize,
                pageNum
        );
        return Result.success(pageResponse);
    }

    /**
     * 根据标签ID获取文章列表
     *
     * @param tagId    标签ID
     * @param pageSize    每页大小
     * @param pageNum     页码
     * @return 文章列表
     */
    @GetMapping("/tag/{tagId}")
    public Result<PageResult<ArticleUserVO>> getArticlesByTag(@PathVariable Long tagId,
                                                              @RequestParam int pageSize,
                                                              @RequestParam int pageNum) {
        log.info("根据标签ID获取文章列表, 标签ID:{}", tagId);
        // 设置标签ID到查询参数中
        List<ArticleUserVO> ArticleUserVOList = articleService.getArticleUsersByTag(tagId, pageSize, pageNum);
        log.info("根据标签ID: {} 查询到的文章列表: {}", tagId, ArticleUserVOList);
        int total = 0;
        if(ArticleUserVOList != null && !ArticleUserVOList.isEmpty()){
            total = ArticleUserVOList.size();
        }
        PageResult<ArticleUserVO> pageResponse = PageResult.build(
                ArticleUserVOList,
                (long) total,
                pageSize,
                pageNum
        );
        return Result.success(pageResponse);
    }

    /**
     * 提交文章举报
     *
     * @param articleId  文章ID
     * @param reportData 举报数据 {reportReason, reportDescription}
     * @return 举报结果
     */
    @PostMapping("/{articleId}/report")
    public Result<?> submitReport(@PathVariable Long articleId, @RequestBody Object reportData) {
        log.info("提交文章举报, 文章ID:{}, 举报数据:{}", articleId, reportData);
        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            return Result.error(ResponseCode.ARTICLE_NOT_FOUND);
        }
        // TODO: 实现文章举报功能
        return Result.success();
    }
}
