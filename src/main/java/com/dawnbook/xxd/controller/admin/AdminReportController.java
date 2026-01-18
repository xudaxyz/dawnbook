package com.dawnbook.xxd.controller.admin;

import com.dawnbook.xxd.annotation.RequireAdmin;
import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.dto.admin.ReportQueryDTO;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.service.ReportService;
import com.dawnbook.xxd.vo.ArticleReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 举报管理Controller(后台)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequireAdmin
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    /**
     * 获取举报列表
     *
     * @param queryDTO 查询条件
     * @return 举报列表
     */
    @GetMapping
    public Result<?> getReportList(ReportQueryDTO queryDTO) {
        log.info("获取举报列表, 查询条件：{}", queryDTO);
        PageResult<ArticleReportVO> reportList = reportService.getReportList(queryDTO);
        if (reportList != null) {
            return Result.success(reportList);
        } else {
            return Result.error(ResponseCode.REPORTS_NOT_FOUND);
        }
    }

    /**
     * 获取举报详情
     *
     * @param id 举报ID
     * @return 举报详情
     */
    @GetMapping("/{id}")
    public Result<ArticleReportVO> getReportDetail(@PathVariable Long id) {
        log.info("获取举报详情, 举报ID：{}", id);
        return Result.success(reportService.getReportDetail(id));
    }

    /**
     * 处理举报
     *
     * @param articleReport 处理信息
     * @return 处理结果
     */
    @PutMapping("/handle")
    public Result<Boolean> handleReport(@RequestBody ArticleReport articleReport) {
        log.info("处理举报, 处理信息：{}", articleReport);
        Boolean result = reportService.handleReport(articleReport);
        return Result.success(result);
    }

    /**
     * 忽略举报
     *
     * @param id        举报ID
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    @PutMapping("/ignore/{id}")
    public Result<Boolean> ignoreReport(@PathVariable Long id, @RequestParam Long handlerId) {
        return Result.success(reportService.ignoreReport(id, handlerId));
    }

    /**
     * 删除举报
     *
     * @param id 举报ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteReport(@PathVariable Long id) {
        return Result.success(reportService.deleteReport(id));
    }

    /**
     * 批量处理举报
     *
     * @param ids          举报ID列表
     * @param status       处理状态
     * @param handleResult 处理结果
     * @param handlerId    处理人ID
     * @return 处理结果
     */
    @PutMapping("/batch/handle")
    public Result<Boolean> batchHandleReports(@RequestParam List<Long> ids,
                                              @RequestParam Integer status,
                                              @RequestParam(required = false) String handleResult,
                                              @RequestParam Long handlerId) {
        return Result.success(reportService.batchHandleReports(ids, status, handleResult, handlerId));
    }

    /**
     * 批量忽略举报
     *
     * @param ids       举报ID列表
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    @PutMapping("/batch/ignore")
    public Result<Boolean> batchIgnoreReports(@RequestParam List<Long> ids,
                                              @RequestParam Long handlerId) {
        return Result.success(reportService.batchIgnoreReports(ids, handlerId));
    }

    /**
     * 批量删除举报
     *
     * @param ids 举报ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteReports(@RequestParam List<Long> ids) {
        return Result.success(reportService.batchDeleteReports(ids));
    }
}