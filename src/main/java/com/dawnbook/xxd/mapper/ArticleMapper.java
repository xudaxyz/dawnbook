package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AdminArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.vo.ArticleDetailVO;
import com.dawnbook.xxd.vo.ArticleManageVO;
import com.dawnbook.xxd.vo.ArticleStatResultVO;
import com.dawnbook.xxd.vo.ArticleStatVO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.vo.PendingArticleVO;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ArticleMapper {

    Article selectById(@NotNull Long articleId);

    List<ArticleUserVO> selectArticleUsers(@Param("query") ArticleQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    List<Article> selectUserArticles(@Param("query") ArticleQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    ArticleDetailVO selectArticleDetailById(@Param("articleId") Long articleId);

    int countByQuery(@Param("query") ArticleQueryDTO queryDTO);

    int countByAdminQuery(@Param("query") AdminArticleQueryDTO queryDTO);

    int insert(Article article);

    int update(Article article);

    int setArticleTop(Long id, int top);

    void updateViewCount(Long id);

    void updateLikeCount(@Param("id") Long id, @Param("increment") int increment);

    void updateCommentCount(@Param("id") Long id, @Param("increment") int increment);

    void updateCollectCount(@Param("id") Long id, @Param("increment") int increment);

    void updateShareCount(@Param("id") Long id, @Param("increment") int increment);

    int updateArticleStatus(@Param("id") Long id, @Param("status") Integer status);

    int permanentlyDelete(Long id);

    ArticleStatResultVO selectUserArticleStats(Long userId, LocalDateTime startTime);
    
    /**
     * 获取管理员文章统计数据
     *
     * @param startTime 开始时间
     * @return 统计数据
     */
    ArticleStatResultVO selectAdminArticleStats(LocalDateTime startTime);
    
    /**
     * 获取今日新增文章数
     * @return 今日新增文章数
     */
    long countTodayNewArticles();
    
    /**
     * 获取昨日新增文章数
     * @return 昨日新增文章数
     */
    long countYesterdayNewArticles();
    
    /**
     * 获取总文章数
     * @return 总文章数
     */
    long countTotalArticles();

    /**
     * 获取用户文章趋势数据
     *
     * @param userId    用户ID
     * @param startTime 开始时间
     * @return 趋势数据列表
     */
    List<ArticleStatVO> selectUserArticleTrends(Long userId, LocalDateTime startTime);

    /**
     * 根据查询条件获取文章管理VO列表
     *
     * @param queryDTO 查询条件
     * @param offset   偏移量
     * @param limit    限制数量
     * @return 文章管理VO列表
     */
    List<ArticleManageVO> selectArticleManageList(@Param("query") AdminArticleQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据查询条件获取待审核文章VO列表
     *
     * @param queryDTO 查询条件
     * @param offset   偏移量
     * @param limit    限制数量
     * @return 待审核文章VO列表
     */
    List<PendingArticleVO> selectPendingArticles(@Param("query") AuditArticleQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计待审核文章总数
     *
     * @param queryDTO 查询条件
     * @return 总数
     */
    int countPendingArticles(@Param("query") AuditArticleQueryDTO queryDTO);

    /**
     * 获取最新文章列表
     *
     * @param limit 数量
     * @return 最新文章列表
     */
    List<Article> selectLatestArticles(@Param("limit") int limit);

    /**
     * 获取热门文章列表
     *
     * @param limit 数量
     * @return 热门文章列表
     */
    List<ArticleUserVO> selectHotArticles(@Param("limit") int limit);
    
    /**
     * 获取总点赞数
     * @return 总点赞数
     */
    Long countTotalLikes();
    
    /**
     * 获取今日新增点赞数
     * @return 今日新增点赞数
     */
    Long countTodayNewLikes();
    
    /**
     * 获取昨日新增点赞数
     * @return 昨日新增点赞数
     */
    Long countYesterdayNewLikes();
}