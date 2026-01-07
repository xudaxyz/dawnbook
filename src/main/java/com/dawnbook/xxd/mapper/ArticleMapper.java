package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.dto.ArticleQueryDTO;
import com.dawnbook.xxd.dto.admin.AuditArticleQueryDTO;
import com.dawnbook.xxd.entity.model.Article;
import com.dawnbook.xxd.vo.PendingArticleVO;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章Mapper接口
 */
@Mapper
public interface ArticleMapper {

    /**
     * 根据ID查询文章
     *
     * @param articleId 文章ID
     * @return 文章对象
     */
    Article selectById(@NotNull Long articleId);

    /**
     * 根据作者ID查询当前作者的文章列表
     *
     * @param userId 作者ID
     * @return 文章列表
     */
    List<Article> selectByUserId(Long userId);

    /**
     * 根据查询条件查询所有文章(支持分页)
     *
     * @param articleQueryDTO 查询参数
     * @return 文章列表
     */
    List<Article> selectAll(ArticleQueryDTO articleQueryDTO);

    /**
     * 根据查询条件获取文章列表, 支持分页、状态筛选和搜索
     *
     * @param queryDTO 查询条件
     * @param offset   偏移量
     * @param limit    限制数量
     * @return 文章列表
     */
    List<Article> selectByQueryWithPagination(@Param("query") ArticleQueryDTO queryDTO, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据查询条件获取文章总数
     *
     * @param queryDTO 查询条件
     * @return 文章总数
     */
    int selectTotalByQuery(@Param("query") ArticleQueryDTO queryDTO);

    /**
     * 新增文章
     *
     * @param article 文章对象
     * @return 影响行数
     */
    int insert(Article article);

    /**
     * 更新文章信息
     *
     * @param article 文章对象
     * @return 影响行数
     */
    int update(Article article);

    /**
     * 设置文章置顶
     *
     * @param id 文章ID
     * @param isTop 是否置顶: 1-置顶; 0-不置顶
     * @return 影响行数
     */
    int setArticleTop(Long id, int isTop);

    /**
     * 更新文章浏览量
     *
     * @param id 文章ID
     */
    void updateViewCount(Long id);

    /**
     * 更新文章点赞数
     *
     * @param id        文章ID
     * @param increment 增加或减少的数量
     */
    void updateLikeCount(@Param("id") Long id, @Param("increment") int increment);

    /**
     * 更新文章评论数
     *
     * @param id        文章ID
     * @param increment 增加或减少的数量
     */
    void updateCommentCount(@Param("id") Long id, @Param("increment") int increment);

    /**
     * 更新文章收藏数
     *
     * @param id        文章ID
     * @param increment 增加或减少的数量
     */
    void updateCollectCount(@Param("id") Long id, @Param("increment") int increment);

    /**
     * 更新文章分享数
     *
     * @param id        文章ID
     * @param increment 增加或减少的数量
     */
    void updateShareCount(@Param("id") Long id, @Param("increment") int increment);

    /**
     * 更新文章状态
     * @param id 文章ID
     * @param status 文章状态
     * @return 影响行数
     */
    int updateArticleStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 删除文章(逻辑删除)
     *
     * @param id 文章ID
     */
    void delete(Long id);

    /**
     * 删除文章(物理删除)
     *
     * @param id 文章ID
     * @return 影响行数
     */
    int permanentlyDelete(Long id);

    /**
     * 根据文章ID判断文章是否存在
     *
     * @param articleId 文章ID
     * @return true:存在, false:不存在
     */
    boolean existsById(@NotNull Long articleId);

    /**
     * 根据文章ID列表查询文章(仅返回部分字段)
     * @param articleIds 文章ID列表
     * @return 文章列表(仅返回部分字段)
     */
    List<Article> selectBasicByIds(List<Long> articleIds);

    /**
     * 根据文章ID列表查询文章(返回所有字段)
     * @param articleIds 文章ID列表
     * @return 文章列表(返回所有字段)
     */
    List<Article> selectAllByIds(List<Long> articleIds);

    /**
     * 获取待审核文章列表
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 待审核文章列表
     */
    List<PendingArticleVO> selectPendingArticles(@Param("query")AuditArticleQueryDTO auditArticleQueryDTO, @Param("offset") int offset, @Param("limit") int pageSize);

    /**
     * 获取待审核文章数量
     * @return 待审核文章数量
     */
    int selectPendingArticlesCount(@Param("query")AuditArticleQueryDTO auditArticleQueryDTO);

}