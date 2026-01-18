package com.dawnbook.xxd.mapper;

import com.dawnbook.xxd.dto.admin.CommentQueryDTO;
import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import com.dawnbook.xxd.vo.CommentUserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper接口
 */
@Mapper
public interface CommentMapper {
    /**
     * 根据ID查询评论
     *
     * @param id 评论ID
     * @return 评论对象
     */
    Comment selectById(Long id);

    /**
     * 根据文章ID查询评论列表
     *
     * @param articleId 文章ID
     * @return 评论查询结果列表
     */
    List<Comment> selectByArticleId(Long articleId);

    /**
     * 分页根据文章ID查询评论列表, 包含用户信息
     *
     * @param articleId 文章ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 评论VO列表
     */
    List<ArticleCommentVO> selectByArticleIdWithUser(@Param("articleId") Long articleId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据用户ID查询评论列表
     *
     * @param userId 用户ID
     * @return 评论列表
     */
    List<Comment> selectByUserId(Long userId);

    /**
     * 根据父评论ID查询子评论列表
     *
     * @param parentId 父评论ID
     * @return 评论列表
     */
    List<Comment> selectByParentId(Long parentId);

    /**
     * 新增评论
     *
     * @param comment 评论对象
     * @return 影响行数
     */
    int insert(Comment comment);

    /**
     * 更新评论信息
     *
     * @param comment 评论对象
     * @return 影响行数
     */
    int update(Comment comment);

    /**
     * 删除评论
     *
     * @param id 评论ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新评论点赞数
     *
     * @param id 评论ID
     */
    void updateLikeCount(Long id);

    /**
     * 管理员查询评论总数
     *
     * @param commentQueryDTO 查询参数
     * @return 评论总数
     */
    long countByAdmin(@Param("query") CommentQueryDTO commentQueryDTO, @Param("deleted") Integer deleted);

    /**
     * 管理员根据条件查询评论列表
     *
     * @param commentQueryDTO 查询条件
     * @return 评论列表
     */
    List<CommentUserVO> selectByAdminQuery(@Param("query") CommentQueryDTO commentQueryDTO, @Param("offset") int offset, @Param("limit") int limit );
    
    /**
     * 获取今日新增评论数
     * @return 今日新增评论数
     */
    long countTodayNewComments();
    
    /**
     * 获取昨日新增评论数
     * @return 昨日新增评论数
     */
    long countYesterdayNewComments();
    
    /**
     * 获取总评论数
     * @return 总评论数
     */
    long countTotalComments();
}