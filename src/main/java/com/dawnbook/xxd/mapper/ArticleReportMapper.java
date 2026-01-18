package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.entity.model.ArticleReport;
import com.dawnbook.xxd.vo.ArticleReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章举报Mapper接口
 */
@Mapper
public interface ArticleReportMapper {

    /**
     * 提交举报
     *
     * @param articleReport 举报信息
     * @return 影响行数
     */
    int insert(ArticleReport articleReport);

    /**
     * 根据ID查询举报
     *
     * @param id 举报ID
     * @return 举报信息
     */
    ArticleReport selectById(Long id);

    /**
     * 查询所有举报
     *
     * @param status 举报状态
     * @return 举报列表
     */
    List<ArticleReport> selectAllReports(Integer status);

    /**
     * 更新举报状态
     *
     * @param id     举报ID
     * @param status 举报状态
     * @return 影响行数
     */
    int updateReportStatus(Long id, Integer status, Long handlerId, String handleResult);

    /**
     * 根据文章ID查询举报数量
     *
     * @param articleId 文章ID
     * @return 举报数量
     */
    int countByArticleId(Long articleId);

    /**
     * 检查用户是否已举报过该文章
     *
     * @param articleId 文章ID
     * @param reporterId 举报人ID
     * @return 举报记录数
     */
    int countByArticleIdAndReporterId(Long articleId, Long reporterId);

    /**
     * 获取用户举报历史记录
     *
     * @param reporterId 举报人ID
     * @param offset 偏移量
     * @param limit 每页条数
     * @return 举报记录列表
     */
    List<ArticleReportVO> selectUserReportHistory(@Param("reporterId") Long reporterId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取用户举报历史记录总数
     *
     * @param reporterId 举报人ID
     * @return 举报记录总数
     */
    int countUserReportHistory(@Param("reporterId") Long reporterId);
}