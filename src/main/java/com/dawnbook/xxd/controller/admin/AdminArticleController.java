package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.constant.ArticleStatus;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.dto.admin.AdminArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleDTO;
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
    public Result<PageResult<ArticleManageVO>> getAllArticles(@ModelAttribute AdminArticleQueryDTO adminArticleQueryDTO) {
        log.info("后台获取所有文章");
        PageResult<ArticleManageVO> result = articleService.getArticleManageList(adminArticleQueryDTO);
        return Result.success(result);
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
    @PostMapping("/{articleId}/top")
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
        PageResult<PendingArticleVO> result = articleService.getPendingArticles(auditArticleQueryDTO);
        return Result.success(result);
    }

    /**
     * 审核文章
     */
    @PostMapping("/{articleId}/audit")
    @RequireAdmin
    public Result<?> auditArticle(@PathVariable Long articleId,
                                  @RequestBody AuditArticleDTO auditArticleDTO) {
        log.info("审核文章: {}", articleId);

        boolean result = false;
        if (ArticleStatus.PUBLISHED.equals(auditArticleDTO.getStatus())) {
            result = articleService.auditArticlePass(articleId);
        } else if (ArticleStatus.OFFLINE.equals(auditArticleDTO.getStatus())) {
            result = articleService.auditArticleReject(articleId, auditArticleDTO.getReason());
        }
        if (result) {
            return Result.success();
        } else {
            return Result.error(ResponseCode.ARTICLE_AUDIT_FAILED);
        }
    }
}
