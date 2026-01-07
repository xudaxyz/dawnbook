package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.exception.ForbiddenException;
import com.dawnbook.xxd.service.ArticleService;
import com.dawnbook.xxd.vo.ArticleManageVO;
import com.dawnbook.xxd.vo.PendingArticleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台文章控制器
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/article")
public class AdminArticleController {

    private final ArticleService articleService;

    /**
     * 获取所有文章
     */
    @GetMapping("/all")
    @RequireAdmin
    public Result<PageResult<ArticleManageVO>> getAllArticles(@ModelAttribute ArticleQueryDTO articleQueryDTO) {
        log.info("后台获取所有文章");
        List<ArticleManageVO> articleManageVOList = articleService.getArticleManageList(articleQueryDTO);
        log.debug("当前获取到的文章列表: {}", articleManageVOList);
        int articleCount = articleService.countArticles(articleQueryDTO);
        PageResult<ArticleManageVO> pageResult = PageResult.build(articleManageVOList,
                (long) articleCount,
                articleQueryDTO.getPageNum(),
                articleQueryDTO.getPageSize());

        return Result.success(pageResult);
    }


    /**
     * 删除文章
     */
    @DeleteMapping("/{articleId}")
    @RequireAdmin
    public Result<?> deleteArticle(@PathVariable Long articleId) {
        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        boolean success = articleService.deleteArticle(articleId);
        if (success) {
            return Result.success();
        } else {
            throw new BusinessException(ResponseCode.ARTICLE_DELETE_FAILED);
        }
    }

    /**
     * 设置文章置顶状态(需要登录且是作者或管理员)
     */
    @PutMapping("/{articleId}/top")
    @RequireAuth
    public Result<?> setArticleTop(@PathVariable Long articleId,
                                   @RequestParam Boolean top,
                                   @CurrentUser User currentUser) {
        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 检查权限：只有文章作者或管理员可以置顶文章
        if (!existingArticle.getUserId().equals(currentUser.getId()) && !UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
            throw new ForbiddenException("无权限设置文章置顶");
        }

        // 调用服务层方法更新置顶状态
        boolean success = articleService.setArticleTop(articleId, top);
        if (success) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_UPDATE_FAILED);
        }
    }

    /**
     * 获取待审核文章列表
     */
    @GetMapping("/pending")
    @RequireAdmin
    public Result<PageResult<PendingArticleVO>> getPendingArticles(@ModelAttribute AuditArticleQueryDTO auditArticleQueryDTO) {
        log.info("获取待审核文章列表");
        List<PendingArticleVO> pendingArticles = articleService.getPendingArticles(auditArticleQueryDTO);
        int totalCount = articleService.getPendingArticlesCount(auditArticleQueryDTO);
        PageResult<PendingArticleVO> pageResult = PageResult.build(pendingArticles, (long) totalCount, auditArticleQueryDTO.getPageNum(), auditArticleQueryDTO.getPageSize());
        return Result.success(pageResult);
    }

    /**
     * 审核文章
     */
    @PostMapping("/{articleId}/audit")
    @RequireAdmin
    public Result<?> auditArticle(@PathVariable Long articleId,
                                  @RequestParam Integer status,
                                  @RequestParam(required = false) String reason) {
        log.info("审核文章: {}", articleId);
        // 检查文章是否存在
        Article existingArticle = articleService.getArticleById(articleId);
        if (existingArticle == null) {
            throw new BusinessException(ResponseCode.ARTICLE_NOT_FOUND);
        }

        // 调用服务层方法审核文章
//        boolean success = articleService.auditArticle(articleId, status, reason);
//        if (success) {
//            return Result.success();
//        } else {
//            return Result.error(ResponseCode.ARTICLE_UPDATE_FAILED);
//        }
        return Result.success();
    }
}
