package com.dawnbook.xxd.service;

import com.dawnbook.xxd.dto.admin.CommentQueryDTO;
import com.dawnbook.xxd.entity.model.Comment;
import com.dawnbook.xxd.vo.ArticleCommentVO;
import com.dawnbook.xxd.vo.CommentUserVO;

import java.util.List;

/**
 * 评论Service接口
 */
public interface CommentService {
    /**
     * 根据ID查询评论
     * @param id 评论ID
     * @return 评论对象
     */
    Comment getCommentById(Long id);
    

    /**
     * 分页获取文章评论
     * @param articleId 文章ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 评论列表
     */
    List<ArticleCommentVO> getCommentsByArticleId(Long articleId, Integer pageNum, Integer pageSize);
    
    /**
     * 根据用户ID获取评论列表
     * @param userId 用户ID
     * @return 评论列表
     */
    List<Comment> getCommentsByUserId(Long userId);
    
    /**
     * 获取评论的回复列表
     * @param parentId 父评论ID
     * @return 回复列表
     */
    List<Comment> getRepliesByParentId(Long parentId);
    
    /**
     * 创建评论
     * @param comment 评论对象
     * @return 创建结果
     */
    boolean createComment(Comment comment);
    
    /**
     * 更新评论
     * @param comment 评论对象
     * @return 更新结果
     */
    boolean updateComment(Comment comment);
    
    /**
     * 删除评论
     * @param id 评论ID
     * @return 删除结果
     */
    boolean deleteComment(Long id);
    
    /**
     * 增加评论点赞数
     * @param id 评论ID
     */
    void increaseLikeCount(Long id);

    /**
     * 评论点赞
     * @param id 评论ID
     * @param userId 用户ID
     * @return 点赞结果
     */
    boolean likeComment(Long id, Long userId);
    

    /**
     * 管理员获取评论列表
     * @param commentQueryDTO 查询参数
     * @return 评论列表
     */
    List<CommentUserVO> getCommentsByAdmin(CommentQueryDTO commentQueryDTO);
    
    /**
     * 获取评论总数
     * @param commentQueryDTO 查询参数
     * @return 评论总数
     */
    long getCommentCount(CommentQueryDTO commentQueryDTO);
    
    /**
     * 审核评论
     * @param id 评论ID
     * @param status 审核状态
     * @return 审核结果
     */
    boolean approveComment(Long id, int status);
    
    /**
     * 获取今日新增评论数
     * @return 今日新增评论数
     */
    long getTodayNewComments();
    
    /**
     * 获取昨日新增评论数
     * @return 昨日新增评论数
     */
    long getYesterdayNewComments();
    
    /**
     * 获取总评论数
     * @return 总评论数
     */
    long getTotalComments();
}