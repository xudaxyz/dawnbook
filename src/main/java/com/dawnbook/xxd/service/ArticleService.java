package com.dawnbook.xxd.service;

import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.vo.ArticleManageVO;
import com.dawnbook.xxd.vo.ArticleUserVO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.entity.model.Tag;
import com.dawnbook.xxd.vo.ArticleDetailVO;
import com.dawnbook.xxd.vo.PendingArticleVO;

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
     * 根据作者ID获取文章列表
     *
     * @param userId 作者ID
     * @return 文章列表
     */
    List<Article> getArticlesByUserId(Long userId);

    /**
     * 获取文章详情
     *
     * @param articleId 文章ID，用于标识需要获取的具体文章
     * @return 文章详情VO
     */
    ArticleDetailVO getArticleDetail(Long articleId);

    /**
     * 查询文章列表
     *
     * @param queryDTO 查询条件
     * @return 文章列表
     */
    List<Article> getArticlesByQuery(ArticleQueryDTO queryDTO);

    /**
     * 根据查询条件获取文章总数
     *
     * @param queryDTO 查询条件
     * @return 文章总数
     */
    int getTotalArticlesByQuery(ArticleQueryDTO queryDTO);

    /**
     * 查询文章总数
     *
     * @param queryDTO 查询条件
     * @return 文章总数
     */
    int countArticles(ArticleQueryDTO queryDTO);

    /**
     * 创建文章
     *
     * @param article 文章对象
     * @param tagList 标签列表
     * @return 创建结果
     */
    boolean createArticle(Article article, List<Tag> tagList);

    /**
     * 更新文章
     *
     * @param article 文章对象
     * @param tagList 标签列表
     * @return 更新结果
     */
    boolean updateArticle(Article article, List<Tag> tagList);

    /**
     * 逻辑删除文章(移至回收站)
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
     * @param increment 增加或减少的数量
     */
    void updateLikeCount(Long articleId, int increment);

    /**
     * 更新文章评论数
     *
     * @param articleId 文章ID
     * @param increment 增加或减少的数量
     */
    void updateCommentCount(Long articleId, int increment);

    /**
     * 增加文章分享数
     *
     * @param articleId 文章ID
     * @param increment 增加或减少的数量
     */
    void updateShareCount(Long articleId, int increment);

    /**
     * 检查文章是否存在
     *
     * @param articleId 文章ID
     * @return true:存在, false:不存在
     */
    boolean existsArticleById(Long articleId);

    /**
     * 恢复文章(从回收站恢复)
     *
     * @param articleId 文章ID
     * @return 恢复结果
     */
    boolean restoreArticle(Long articleId);

    /**
     * 搜索文章
     *
     * @param articleQueryDto 文章查询条件
     * @return 文章列表
     */
    List<ArticleUserVO> searchArticles(ArticleQueryDTO articleQueryDto);

    /**
     * 根据类型获取文章列表(支持最新、热门、推荐)
     *
     * @param articleType 文章类型 (支持最新、热门、推荐)
     * @param pageSize    每页大小
     * @param pageNum     页码
     * @return 文章列表
     */
    List<ArticleUserVO> getArticlesByType(String articleType, int pageSize, int pageNum);

    /**
     * 根据分类ID获取文章用户列表
     *
     * @param categoryId 分类ID
     * @param pageSize   每页大小
     * @param pageNum    页码
     * @return 文章用户列表
     */
    List<ArticleUserVO> getArticleUsersByCategory(Long categoryId, int pageSize, int pageNum);

    /**
     * 根据标签ID获取文章用户列表
     *
     * @param tagId    标签ID
     * @param pageSize 每页大小
     * @param pageNum  页码
     * @return 文章用户列表
     */
    List<ArticleUserVO> getArticleUsersByTag(Long tagId, int pageSize, int pageNum);

    /**
     * 获取文章列表
     *
     * @param queryDTO 查询条件
     * @return 文章用户列表
     */
    List<ArticleUserVO> getArticlesList(ArticleQueryDTO queryDTO);

    /**
     * 获取文章列表
     *
     * @param queryDTO 查询条件
     * @return 文章用户列表
     */
    List<ArticleManageVO> getArticleManageList(ArticleQueryDTO queryDTO);

    /**
     * 获取待审核文章列表
     *
     * @param auditArticleQueryDTO 查询条件
     * @return 待审核文章列表
     */
    List<PendingArticleVO> getPendingArticles(AuditArticleQueryDTO auditArticleQueryDTO);

    /**
     * 获取待审核文章数量
     *
     * @param auditArticleQueryDTO 查询条件
     * @return 待审核文章数量
     */
    int getPendingArticlesCount(AuditArticleQueryDTO auditArticleQueryDTO);
}