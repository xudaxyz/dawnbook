package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.ReportStatus;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.mapper.ArticleReportMapper;
import com.dawnbook.xxd.service.ArticleReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章举报服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleReportServiceImpl implements ArticleReportService {

    private final ArticleReportMapper articleReportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitReport(Long articleId, Long reporterId, Integer reportReason, String reportDescription) {
        log.info("提交文章举报: articleId={}, reporterId={}, reportReason={}", articleId, reporterId, reportReason);
        
        ArticleReport report = new ArticleReport();
        report.setArticleId(articleId);
        report.setReporterId(reporterId);
        report.setReportReason(reportReason);
        report.setReportDescription(reportDescription);
        report.setStatus(ReportStatus.PENDING); // 0-待处理
        report.setDeleted(DawnConstant.NOT_DELETED);
        report.setCreateTime(LocalDateTime.now());
        report.setUpdateTime(LocalDateTime.now());

        int result = articleReportMapper.insert(report);
        return result > 0;
    }

    @Override
    public ArticleReport getReportById(Long id) {
        return articleReportMapper.selectById(id);
    }

    @Override
    public List<ArticleReport> getAllReports(Integer status) {
        return articleReportMapper.selectAllReports(status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleReport(Long id, Integer status, Long handlerId, String handleResult) {
        log.info("处理文章举报: id={}, status={}, handlerId={}", id, status, handlerId);
        
        int result = articleReportMapper.updateReportStatus(id, status, handlerId, handleResult);
        return result > 0;
    }

    @Override
    public int getReportCountByArticleId(Long articleId) {
        return articleReportMapper.countByArticleId(articleId);
    }
}