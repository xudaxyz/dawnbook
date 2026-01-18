package com.dawnbook.xxd.service;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.vo.ArticleReportVO;

import java.util.List;

/**
 * 文章举报服务接口
 */
public interface ArticleReportService {

    /**
     * 提交文章举报
     *
     * @param articleId         被举报的文章ID
     * @param reporterId        举报人ID
     * @param reportReason      举报原因
     * @param reportDescription 举报描述
     * @return 举报是否成功
     */
    boolean submitReport(Long articleId, Long reporterId, Integer reportReason, String reportDescription);

    /**
     * 根据ID查询举报
     *
     * @param id 举报ID
     * @return 举报信息
     */
    ArticleReport getReportById(Long id);

    /**
     * 查询所有举报
     *
     * @param status 举报状态
     * @return 举报列表
     */
    List<ArticleReport> getAllReports(Integer status);

    /**
     * 处理举报
     *
     * @param id           举报ID
     * @param status       处理状态
     * @param handlerId    处理人ID
     * @param handleResult 处理结果
     * @return 处理是否成功
     */
    boolean handleReport(Long id, Integer status, Long handlerId, String handleResult);

    /**
     * 根据文章ID查询举报数量
     *
     * @param articleId 文章ID
     * @return 举报数量
     */
    int getReportCountByArticleId(Long articleId);

    /**
     * 获取用户举报历史记录
     *
     * @param reporterId 举报人ID
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @return 举报历史记录分页结果
     */
    PageResult<ArticleReportVO> getUserReportHistory(Long reporterId, int pageNum, int pageSize);
}