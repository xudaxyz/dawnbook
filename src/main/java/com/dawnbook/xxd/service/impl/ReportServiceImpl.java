package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.constant.ReportReasonEnum;
import com.dawnbook.xxd.dto.admin.ReportQueryDTO;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.mapper.ReportMapper;
import com.dawnbook.xxd.service.ReportService;
import com.dawnbook.xxd.service.NotificationService;
import com.dawnbook.xxd.vo.ArticleReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报Service实现类
 */
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final NotificationService notificationService;

    /**
     * 获取举报列表
     *
     * @param queryDTO 查询条件
     * @return 举报列表
     */
    @Override
    public PageResult<ArticleReportVO> getReportList(ReportQueryDTO queryDTO) {
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();

        // 查询举报列表
        List<ArticleReportVO> reportList = reportMapper.selectReportList(queryDTO, offset, queryDTO.getPageSize());

        // 查询举报总数
        long total = reportMapper.countReports(queryDTO);

        // 构建分页结果
        return PageResult.build(reportList, total, offset, queryDTO.getPageSize());
    }

    /**
     * 获取举报详情
     *
     * @param id 举报ID
     * @return 举报详情
     */
    @Override
    public ArticleReportVO getReportDetail(Long id) {
        ArticleReportVO articleReportVO = reportMapper.selectReportById(id);
        // 获取举报原因, 而不是状态
        Integer reportReason = articleReportVO.getReportReason();
        if (ReportReasonEnum.SPAM.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.SPAM.getDesc());
        } else if (ReportReasonEnum.SENSITIVE.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.SENSITIVE.getDesc());
        } else if (ReportReasonEnum.VIOLATION.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.VIOLATION.getDesc());
        } else if (ReportReasonEnum.PLAGIARISM.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.PLAGIARISM.getDesc());
        } else if (ReportReasonEnum.FRAUD.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.FRAUD.getDesc());
        } else if (ReportReasonEnum.OTHER.getCode().equals(reportReason)) {
            articleReportVO.setReportReasonText(ReportReasonEnum.OTHER.getDesc());
        } else {
            articleReportVO.setReportReasonText(ReportReasonEnum.OTHER.getDesc());
        }
        return articleReportVO;
    }

    /**
     * 处理举报
     *
     * @param articleReport 举报处理信息
     * @return 处理结果
     */
    @Override
    public Boolean handleReport(ArticleReport articleReport) {
        // 获取举报信息, 以便获取举报人ID
        ArticleReport originalReport = reportMapper.getArticleReportById(articleReport.getId());
        if (originalReport == null) {
            return false;
        }
        // 设置处理时间
        articleReport.setHandleTime(LocalDateTime.now());
        // 调用Mapper更新举报状态
        int result = reportMapper.updateReportStatus(articleReport);
        
        if (result > 0) {
            // 发送举报处理通知
            String statusText = articleReport.getStatus() == 1 ? "已处理" : "已忽略";
            String title = "举报处理结果通知";
            String content = "您举报的文章已被" + statusText + ", 处理结果：" + articleReport.getHandleResult();
            notificationService.sendNotification(
                    originalReport.getReporterId(),
                    articleReport.getHandlerId(),
                    6, // REPORT_HANDLE
                    articleReport.getArticleId(),
                    title,
                    content
            );
        }
        return result > 0;
    }

    /**
     * 忽略举报
     *
     * @param id        举报ID
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    @Override
    public Boolean ignoreReport(Long id, Long handlerId) {
        ArticleReport articleReport = new ArticleReport();
        articleReport.setId(id);
        articleReport.setStatus(2); // 已忽略
        articleReport.setHandleResult("已忽略");
        articleReport.setHandlerId(handlerId);
        articleReport.setHandleTime(LocalDateTime.now());
        int result = reportMapper.updateReportStatus(articleReport);

        return result > 0;
    }

    /**
     * 删除举报
     *
     * @param id 举报ID
     * @return 删除结果
     */
    @Override
    public Boolean deleteReport(Long id) {
        int result = reportMapper.deleteReportById(id);
        return result > 0;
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
    @Override
    public Boolean batchHandleReports(List<Long> ids, Integer status, String handleResult, Long handlerId) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        // 获取当前时间
        LocalDateTime handleTime = LocalDateTime.now();

        // 调用Mapper批量更新举报状态
        int result = reportMapper.batchUpdateReportStatus(ids, status, handleResult, handlerId, handleTime);
        return result > 0;
    }

    /**
     * 批量忽略举报
     *
     * @param ids       举报ID列表
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    @Override
    public Boolean batchIgnoreReports(List<Long> ids, Long handlerId) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        // 获取当前时间
        LocalDateTime handleTime = LocalDateTime.now();

        // 调用Mapper批量更新举报状态为已忽略
        int result = reportMapper.batchUpdateReportStatus(ids, 2, "已忽略", handlerId, handleTime);
        return result > 0;
    }

    /**
     * 批量删除举报
     *
     * @param ids 举报ID列表
     * @return 删除结果
     */
    @Override
    public Boolean batchDeleteReports(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        // 调用Mapper批量删除举报
        int result = reportMapper.batchDeleteReports(ids);
        return result > 0;
    }

}