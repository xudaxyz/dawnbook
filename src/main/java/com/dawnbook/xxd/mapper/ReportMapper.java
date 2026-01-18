package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.dto.admin.ReportQueryDTO;
import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.vo.ArticleReportVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报Mapper接口
 */
public interface ReportMapper {

    /**
     * 查询举报列表
     *
     * @param queryDTO 查询条件
     * @return 举报列表
     */
    List<ArticleReportVO> selectReportList(@Param("query") ReportQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 查询举报详情
     *
     * @param id 举报ID
     * @return 举报详情
     */
    ArticleReportVO selectReportById(Long id);

    /**
     * 更新举报状态
     *
     * @param articleReport 举报处理信息
     * @return 更新结果
     */
    int updateReportStatus(ArticleReport articleReport);

    /**
     * 删除举报
     *
     * @param id 举报ID
     * @return 删除结果
     */
    int deleteReportById(Long id);

    /**
     * 批量更新举报状态
     *
     * @param ids          举报ID列表
     * @param status       处理状态
     * @param handleResult 处理结果
     * @param handlerId    处理人ID
     * @param handleTime   处理时间
     * @return 更新结果
     */
    int batchUpdateReportStatus(@Param("ids") List<Long> ids,
                                @Param("status") Integer status,
                                @Param("handleResult") String handleResult,
                                @Param("handlerId") Long handlerId,
                                @Param("handleTime") LocalDateTime handleTime);

    /**
     * 批量删除举报
     *
     * @param ids 举报ID列表
     * @return 删除结果
     */
    int batchDeleteReports(@Param("ids") List<Long> ids);

    /**
     * 统计举报数量
     *
     * @param queryDTO 查询条件
     * @return 举报数量
     */
    long countReports(@Param("query") ReportQueryDTO queryDTO);

    /**
     * 获取举报实体
     *
     * @param id 举报ID
     * @return 举报实体
     */
    ArticleReport getArticleReportById(Long id);
}