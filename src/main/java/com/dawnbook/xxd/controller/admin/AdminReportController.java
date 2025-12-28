package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.service.ArticleReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 举报管理控制器（后台）
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/report")
public class AdminReportController {

    private final ArticleReportService articleReportService;

    /**
     * 根据ID查询举报
     *
     * @param id 举报ID
     * @return 举报信息
     */
    @RequireAdmin
    @GetMapping("/{id}")
    public Result<ArticleReport> getReportById(@PathVariable Long id) {
        ArticleReport report = articleReportService.getReportById(id);
        return Result.success(report);
    }

    /**
     * 查询所有举报
     *
     * @param status 举报状态
     * @return 举报列表
     */
    @RequireAdmin
    @GetMapping
    public Result<List<ArticleReport>> getAllReports(@RequestParam(required = false) Integer status) {
        List<ArticleReport> reports = articleReportService.getAllReports(status);
        return Result.success(reports);
    }
}