package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.ArticleReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章举报控制器（前台）
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/articles/{articleId}/reports")
public class ArticleReportController {

    private final ArticleReportService articleReportService;

    /**
     * 提交文章举报
     *
     * @param articleId         被举报的文章ID
     * @param reportReason      举报原因
     * @param reportDescription 举报描述
     * @param currentUser       当前登录用户
     * @return 举报结果
     */
    @RequireAuth
    @PostMapping
    public Result<?> submitReport(@PathVariable Long articleId,
                                  @RequestParam Integer reportReason,
                                  @RequestParam(required = false) String reportDescription,
                                  @CurrentUser User currentUser) {
        log.info("用户提交文章举报: articleId={}, userId={}, reportReason={}", articleId, currentUser.getId(), reportReason);

        boolean result = articleReportService.submitReport(
                articleId,
                currentUser.getId(),
                reportReason,
                reportDescription
        );

        if (result) {
            return Result.success(ResponseCode.REPORT_SUCCESS);
        } else {
            return Result.error(ResponseCode.REPORT_FAILED);
        }
    }


}