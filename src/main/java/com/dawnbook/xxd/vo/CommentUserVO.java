package com.dawnbook.xxd.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后端评论管理响应实体
 */
@Data
public class CommentUserVO {

    /**
     * 评论id
     */
    private Long id;
    /**
     * 评论内容
     */
    private String content;
    /**
     * 评论状态
     */
    private Integer status;
    /**
     * 评论点赞数
     */
    private Long likeCount;
    /**
     * 评论时间
     */
    private LocalDateTime createTime;
    /**
     * 评论文章id
     */
    private Long articleId;
    /**
     * 评论文章标题
     */
    private String articleTitle;
    /**
     * 评论用户id
     */
    private Long userId;
    /**
     * 评论用户名
     */
    private String username;
    /**
     * 评论用户昵称
     */
    private String nickname;

}
