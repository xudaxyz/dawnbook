package com.dawnbook.xxd.vo;

import com.dawnbook.xxd.serializer.AvatarUrlSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章评论响应实体类
 */
@Data
public class ArticleCommentVO {

    /**
     * 评论ID
     */
    private Long commentId;
    /**
     * 父评论ID(用于回复功能, 顶级评论为0)
     */
    private Long parentId;
    /**
     * 评论内容
     */
    private String content;
    /**
     * 评论点赞数
     */
    private Integer likeCount;
    /**
     * 评论状态
     */
    private Integer commentStatus;
    /**
     * 创建时间
     */
    private LocalDateTime commentCreateTime;
    /**
     * 更新时间
     */
    private LocalDateTime commentUpdateTime;
    /**
     * 文章ID
     */
    private Long articleId;
    /**
     * 作者ID
     */
    private Long userId;
    /**
     * 作者名称
     */
    private String username;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 用户状态
     */
    private Integer userStatus;
    /**
     * 用户头像URL
     */
    @JsonSerialize(using = AvatarUrlSerializer.class)
    private String avatar;
    
    /**
     * 回复评论列表
     */
    private List<ArticleCommentVO> replies;

}