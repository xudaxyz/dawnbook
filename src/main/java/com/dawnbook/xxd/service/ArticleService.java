package com.dawnbook.xxd.service;

import com.dawnbook.xxd.common.PageResult;
import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.ArticleTagDTO;
import com.dawnbook.xxd.dto.admin.AdminArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.vo.*;

import java.util.List;

/**
 * 文章Service接口
 */
public interface ArticleService {

    /**
     * 根据ID查询文章
     *
     * @param id 文章ID
     * @return 文章对象
     */
    Article getArticleById(Long id);

    /**
     * 获取文章列表 (支持分页、多条件查询) 
     *
     * @param queryDTO 查询条件
     * @return 文章列表
     */
    PageResult<ArticleUserVO> getArticleList(ArticleQueryDTO queryDTO);

    /**
     * 获取文章详情
     *
     * @param articleId 文章ID
     * @return 文章详情VO
     */
    ArticleDetailVO getArticleDetail(Long articleId);

    /**
     * 获取用户文章列表
     *
     * @param userId   用户ID
     * @param queryDTO 查询条件
     * @return 文章列表
     */
    PageResult<Article> getUserArticles(Long userId, ArticleQueryDTO queryDTO);

    /**
     * 获取用户文章统计数据
     *
     * @param userId 用户ID
     * @param days   统计天数
     * @return 统计数据
     */
    ArticleStatResultVO getUserArticleStats(Long userId, Integer days);
    
    /**
     * 获取今日新增文章数
     * @return 今日新增文章数
     */
    long getTodayNewArticles();
    
    /**
     * 获取昨日新增文章数
     * @return 昨日新增文章数
     */
    long getYesterdayNewArticles();
    
    /**
     * 获取总文章数
     * @return 总文章数
     */
    long getTotalArticles();

    /**
     * 创建文章
     *
     * @param articleTagDTO 文章信息
     * @return 文章ID
     */
    Long createArticle(ArticleTagDTO articleTagDTO);

    /**
     * 更新文章
     *
     * @param articleTagDTO 文章信息
     * @return 更新结果
     */
    boolean updateArticle(ArticleTagDTO articleTagDTO);

    /**
     * 删除文章 (逻辑删除) 
     *
     * @param articleId 文章ID
     * @return 删除结果
     */
    boolean deleteArticle(Long articleId);

    /**
     * 彻底删除文章
     *
     * @param articleId 文章ID
     * @return 删除结果
     */
    boolean permanentlyDeleteArticle(Long articleId);

    /**
     * 恢复文章
     *
     * @param articleId 文章ID
     * @return 恢复结果
     */
    boolean restoreArticle(Long articleId);

    /**
     * 设置文章置顶
     *
     * @param articleId 文章ID
     * @param top       是否置顶
     * @return 设置结果
     */
    boolean setArticleTop(Long articleId, boolean top);

    /**
     * 增加文章浏览量
     *
     * @param articleId 文章ID
     */
    void increaseViewCount(Long articleId);

    /**
     * 更新文章点赞数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    void updateLikeCount(Long articleId, int increment);

    /**
     * 更新文章评论数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    void updateCommentCount(Long articleId, int increment);

    /**
     * 更新文章转发数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    void updateShareCount(Long articleId, int increment);

    /**
     * 更新文章收藏数
     *
     * @param articleId 文章ID
     * @param increment 增量
     */
    void updateCollectCount(Long articleId, int increment);

    PageResult<ArticleManageVO> getArticleManageList(AdminArticleQueryDTO adminArticleQueryDTO);

    PageResult<PendingArticleVO> getPendingArticles(AuditArticleQueryDTO auditArticleQueryDTO);

    /**
     * 审核文章 (通过) 
     *
     * @param articleId 文章ID
     * @return 审核结果
     */
    boolean auditArticlePass(Long articleId);

    /**
     * 审核文章 (拒绝) 
     *
     * @param articleId 文章ID
     * @param reason 拒绝原因
     * @return 审核结果
     */
    boolean auditArticleReject(Long articleId, String reason);

    /**
     * 获取最新文章列表
     * @param limit 数量
     * @return 最新文章列表
     */
    List<Article> getLatestArticles(int limit);

    /**
     * 获取热门文章列表
     * @param limit 数量
     * @return 热门文章列表
     */
    List<ArticleUserVO> getHotArticles(int limit);

    /**
     * 获取总点赞数
     * @return 总点赞数
     */
    long getTotalLikes();

    /**
     * 获取今日新增点赞数
     * @return 今日新增点赞数
     */
    long getTodayNewLikes();

    /**
     * 获取昨日新增点赞数
     * @return 昨日新增点赞数
     */
    long getYesterdayNewLikes();
}