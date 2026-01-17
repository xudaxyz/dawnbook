package com.dawnbook.xxd.service;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.dto.admin.ReportQueryDTO;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.vo.ArticleReportVO;

import java.util.List;

/**
 * 举报Service接口
 */
public interface ReportService {
    
    /**
     * 获取举报列表
     * 
     * @param queryDTO 查询条件
     * @return 举报列表
     */
    PageResult<ArticleReportVO> getReportList(ReportQueryDTO queryDTO);
    
    /**
     * 获取举报详情
     * 
     * @param id 举报ID
     * @return 举报详情
     */
    ArticleReportVO getReportDetail(Long id);
    
    /**
     * 处理举报
     * 
     * @param articleReport 举报处理信息
     * @return 处理结果
     */
    Boolean handleReport(ArticleReport articleReport);
    
    /**
     * 忽略举报
     * 
     * @param id 举报ID
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    Boolean ignoreReport(Long id, Long handlerId);
    
    /**
     * 删除举报
     * 
     * @param id 举报ID
     * @return 删除结果
     */
    Boolean deleteReport(Long id);
    
    /**
     * 批量处理举报
     * 
     * @param ids 举报ID列表
     * @param status 处理状态
     * @param handleResult 处理结果
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    Boolean batchHandleReports(List<Long> ids, Integer status, String handleResult, Long handlerId);
    
    /**
     * 批量忽略举报
     * 
     * @param ids 举报ID列表
     * @param handlerId 处理人ID
     * @return 处理结果
     */
    Boolean batchIgnoreReports(List<Long> ids, Long handlerId);
    
    /**
     * 批量删除举报
     * 
     * @param ids 举报ID列表
     * @return 删除结果
     */
    Boolean batchDeleteReports(List<Long> ids);
}