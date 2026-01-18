package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.constant.ReportStatus;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.mapper.ArticleReportMapper;
import com.dawnbook.xxd.service.ArticleReportService;
import com.dawnbook.xxd.vo.ArticleReportVO;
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

        // 防重复举报检查
        int existingReportCount = articleReportMapper.countByArticleIdAndReporterId(articleId, reporterId);
        if (existingReportCount > 0) {
            log.warn("用户已举报过该文章: articleId={}, reporterId={}", articleId, reporterId);
            return false;
        }

        ArticleReport report = new ArticleReport();
        report.setArticleId(articleId);
        report.setReporterId(reporterId);
        report.setReportReason(reportReason);
        report.setReportDescription(reportDescription);
        report.setStatus(ReportStatus.PENDING); // 0-待处理
        report.setDeleted(DawnConstant.NOT_DELETED);
        report.setCreateTime(LocalDateTime.now());
        report.setUpdateTime(LocalDateTime.now());
        report.setReportTime(LocalDateTime.now()); // 设置举报时间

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

    @Override
    public PageResult<ArticleReportVO> getUserReportHistory(Long reporterId, int pageNum, int pageSize) {
        log.info("获取用户举报历史记录: reporterId={}, pageNum={}, pageSize={}", reporterId, pageNum, pageSize);
        
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        
        // 获取举报记录列表
        List<ArticleReportVO> reportHistory = articleReportMapper.selectUserReportHistory(reporterId, offset, pageSize);
        
        // 获取举报记录总数
        int total = articleReportMapper.countUserReportHistory(reporterId);
        
        // 构建分页结果
        return PageResult.build(reportHistory, (long) total, pageNum, pageSize);
    }
}